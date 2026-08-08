package yamaarashi.soloquests.sync;

import dev.architectury.event.EventResult;
import dev.ftb.mods.ftbquests.events.ObjectCompletedEvent;
import dev.ftb.mods.ftbquests.net.SyncTeamDataMessage;
import dev.ftb.mods.ftbquests.quest.Quest;
import dev.ftb.mods.ftbquests.quest.ServerQuestFile;
import dev.ftb.mods.ftbquests.quest.task.Task;
import dev.ftb.mods.ftbquests.quest.TeamData;
import dev.ftb.mods.ftbteams.api.FTBTeamsAPI;
import dev.ftb.mods.ftbteams.data.PartyTeam;
import net.minecraft.server.level.ServerPlayer;
import yamaarashi.soloquests.net.TeamProgressStatusMessage;

import java.util.Date;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class TeamSyncHandler {

    // 事件注册：任务完成时给全队推送状态（图标实时更新）
    public static void registerEvents() {
        ObjectCompletedEvent.QUEST.register(event -> {
            ServerQuestFile file = ServerQuestFile.INSTANCE;
            if (file == null) return EventResult.pass();
            UUID completerId = event.getData().getTeamId();
            FTBTeamsAPI.api().getManager().getTeamForPlayerID(completerId).ifPresent(team -> {
                for (UUID memberId : team.getMembers()) {
                    ServerPlayer member = file.server.getPlayerList().getPlayer(memberId);
                    if (member != null) {
                        pushTeamStatus(member);
                    }
                }
            });
            return EventResult.pass();
        });
    }

    // C2S 处理：点击同步按钮 → 队伍有人完成则本人走完整完成链
    public static void handleSyncRequest(ServerPlayer player, long questId) {
        ServerQuestFile file = ServerQuestFile.INSTANCE;
        if (file == null) return;

        FTBTeamsAPI.api().getManager().getTeamForPlayerID(player.getUUID()).ifPresent(team -> {
            boolean anyCompleted = team.getMembers().stream()
                    .map(file::getOrCreateTeamData)
                    .anyMatch(data -> data.getCompletedTime(questId).isPresent());

            if (anyCompleted) {
                TeamData data = file.getOrCreateTeamData(player);
                Quest quest = file.getQuest(questId);
                if (quest != null) {
                    // 完整完成链：逐个任务进度拉满 → 触发 markTaskCompleted（任务详情也会显示完成）
                    file.withPlayerContext(player, () -> {
                        for (Task task : quest.getTasks()) {
                            if (!data.isCompleted(task)) {
                                data.setProgress(task, task.getMaxProgress());
                            }
                        }
                    });
                } else {
                    data.setCompleted(questId, new Date());
                }
                new SyncTeamDataMessage(data, true).sendTo(player);
            }
        });
    }

    // 状态推送：登录/换队/完成任务时调用
    public static void pushTeamStatus(ServerPlayer player) {
        ServerQuestFile file = ServerQuestFile.INSTANCE;
        if (file == null) return;

        FTBTeamsAPI.api().getManager().getTeamForPlayerID(player.getUUID()).ifPresent(team -> {
            Set<Long> teamCompleted = new HashSet<>();
            file.forAllQuests(quest -> {
                boolean any = team.getMembers().stream()
                        .map(file::getOrCreateTeamData)
                        .anyMatch(data -> data.getCompletedTime(quest.id).isPresent());
                if (any) {
                    teamCompleted.add(quest.id);
                }
            });
            new TeamProgressStatusMessage(teamCompleted, team instanceof PartyTeam).sendTo(player);
        });
    }
}