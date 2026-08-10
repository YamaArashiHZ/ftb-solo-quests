package yamaarashi.soloquests.sync;

import dev.architectury.event.EventResult;
import dev.ftb.mods.ftblibrary.util.NetworkHelper;
import dev.ftb.mods.ftbquests.events.ObjectCompletedEvent;
import dev.ftb.mods.ftbquests.net.SyncTeamDataMessage;
import dev.ftb.mods.ftbquests.quest.Quest;
import dev.ftb.mods.ftbquests.quest.ServerQuestFile;
import dev.ftb.mods.ftbquests.quest.TeamData;
import dev.ftb.mods.ftbquests.quest.task.Task;
import dev.ftb.mods.ftbteams.api.FTBTeamsAPI;
import dev.ftb.mods.ftbteams.api.Team;
import dev.ftb.mods.ftbteams.data.PartyTeam;
import net.minecraft.server.level.ServerPlayer;
import yamaarashi.soloquests.config.SyncConfigHolder;
import yamaarashi.soloquests.net.TeamProgressStatusMessage;
import yamaarashi.soloquests.net.TeamQuestStatusMessage;

import java.util.Date;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public class TeamSyncHandler {

    // 事件注册：任务完成时向全队推送单任务增量状态（登录/换队仍走全量 pushTeamStatus 兜底）
    public static void registerEvents() {
        ObjectCompletedEvent.QUEST.register(event -> {
            ServerQuestFile file = ServerQuestFile.INSTANCE;
            if (file == null) return EventResult.pass();
            long questId = event.getObject().id;
            UUID completerId = event.getData().getTeamId();
            FTBTeamsAPI.api().getManager().getTeamForPlayerID(completerId).ifPresent(team -> {
                for (UUID memberId : team.getMembers()) {
                    ServerPlayer member = file.server.getPlayerList().getPlayer(memberId);
                    if (member != null) {
                        NetworkHelper.sendTo(member, new TeamQuestStatusMessage(questId, true));
                    }
                }
            });
            return EventResult.pass();
        });
    }

    // C2S 处理：点击同步按钮 → 队伍有人完成则本人走完整完成链
    public static void handleSyncRequest(ServerPlayer player, long questId) {
        if (!SyncConfigHolder.get().isTeamSyncEnabled()) return;

        ServerQuestFile file = ServerQuestFile.INSTANCE;
        if (file == null) return;

        FTBTeamsAPI.api().getManager().getTeamForPlayerID(player.getUUID()).ifPresent(team -> {
            boolean anyCompleted = team.getMembers().stream()
                    .map(file::getNullableTeamData)
                    .filter(Objects::nonNull)
                    .anyMatch(data -> data.getCompletedTime(questId).isPresent());

            if (anyCompleted) {
                TeamData data = file.getOrCreateTeamData(player);
                Quest quest = file.getQuest(questId);
                if (quest != null) {
                    syncQuest(file, player, data, quest);
                } else {
                    data.setCompleted(questId, new Date());
                }
                NetworkHelper.sendTo(player, new SyncTeamDataMessage(data));
            }
        });
    }

    // C2S 处理：同步所有任务 → 迭代扫描直至一轮无进展，天然按依赖拓扑推进（ABC 链一次全同步）
    public static void handleSyncAllRequest(ServerPlayer player) {
        if (!SyncConfigHolder.get().isTeamSyncEnabled()) return;

        ServerQuestFile file = ServerQuestFile.INSTANCE;
        if (file == null) return;

        FTBTeamsAPI.api().getManager().getTeamForPlayerID(player.getUUID()).ifPresent(team -> {
            TeamData data = file.getOrCreateTeamData(player);

            Set<Long> teamCompleted = computeTeamCompleted(file, team);

            Set<Long> synced = new HashSet<>();
            boolean progressed;
            do {
                boolean[] roundProgressed = {false};
                file.forAllQuests(quest -> {
                    if (synced.contains(quest.id) || !teamCompleted.contains(quest.id)) return;
                    if (!data.areDependenciesComplete(quest)) return;
                    syncQuest(file, player, data, quest);
                    synced.add(quest.id);
                    roundProgressed[0] = true;
                });
                progressed = roundProgressed[0];
            } while (progressed);

            NetworkHelper.sendTo(player, new SyncTeamDataMessage(data));
        });
    }

    // 同步单个任务：依赖未满足则跳过（否则进度拉满但任务无法完成会永久卡死）
    private static void syncQuest(ServerQuestFile file, ServerPlayer player, TeamData data, Quest quest) {
        if (!data.areDependenciesComplete(quest)) return;
        file.withPlayerContext(player, () -> {
            for (Task task : quest.getTasks()) {
                if (!data.isCompleted(task)) {
                    if (data.getProgress(task) >= task.getMaxProgress()) {
                        // 进度已满但任务未完成（历史损坏）：先清零再拉满以触发完整完成链
                        data.setProgress(task, 0L);
                    }
                    data.setProgress(task, task.getMaxProgress());
                }
            }
        });
    }

    // 队伍已完成任务集合：只查已存在的档，避免为从未上线的成员创建空档
    private static Set<Long> computeTeamCompleted(ServerQuestFile file, Team team) {
        Set<Long> teamCompleted = new HashSet<>();
        file.forAllQuests(quest -> {
            boolean any = team.getMembers().stream()
                    .map(file::getNullableTeamData)
                    .filter(Objects::nonNull)
                    .anyMatch(memberData -> memberData.getCompletedTime(quest.id).isPresent());
            if (any) {
                teamCompleted.add(quest.id);
            }
        });
        return teamCompleted;
    }

    // 状态推送：登录/换队/完成任务时调用
    public static void pushTeamStatus(ServerPlayer player) {
        ServerQuestFile file = ServerQuestFile.INSTANCE;
        if (file == null) return;

        FTBTeamsAPI.api().getManager().getTeamForPlayerID(player.getUUID()).ifPresent(team -> {
            Set<Long> teamCompleted = computeTeamCompleted(file, team);
            NetworkHelper.sendTo(player, new TeamProgressStatusMessage(teamCompleted, team instanceof PartyTeam, SyncConfigHolder.get().isTeamSyncEnabled()));
        });
    }

    // 换队后：向队伍所有在线成员推送全量状态
    // 新成员在入队前完成的进度不会触发任务完成事件，必须由换队广播刷新旧成员视图（反之离队亦然）
    public static void pushTeamStatusToMembers(Team team) {
        ServerQuestFile file = ServerQuestFile.INSTANCE;
        if (file == null) return;

        for (UUID memberId : team.getMembers()) {
            ServerPlayer member = file.server.getPlayerList().getPlayer(memberId);
            if (member != null) {
                pushTeamStatus(member);
            }
        }
    }
}
