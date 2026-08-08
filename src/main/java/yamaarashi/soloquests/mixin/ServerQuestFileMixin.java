package yamaarashi.soloquests.mixin;

import yamaarashi.soloquests.sync.TeamSyncHandler;

import dev.ftb.mods.ftbquests.events.QuestProgressEventData;
import dev.ftb.mods.ftbquests.integration.PermissionsHelper;
import dev.ftb.mods.ftbquests.net.SyncEditorPermissionMessage;
import dev.ftb.mods.ftbquests.net.SyncQuestsMessage;
import dev.ftb.mods.ftbquests.net.SyncTeamDataMessage;
import dev.ftb.mods.ftbquests.quest.ProgressionMode;
import dev.ftb.mods.ftbquests.quest.Quest;
import dev.ftb.mods.ftbquests.quest.ServerQuestFile;
import dev.ftb.mods.ftbquests.quest.TeamData;
import dev.ftb.mods.ftbquests.quest.task.Task;
import dev.ftb.mods.ftbquests.util.FTBQuestsInventoryListener;
import dev.ftb.mods.ftbteams.api.event.PlayerChangedTeamEvent;
import dev.ftb.mods.ftbteams.api.event.PlayerLoggedInAfterTeamEvent;
import dev.ftb.mods.ftbteams.api.event.TeamCreatedEvent;
import dev.ftb.mods.ftbteams.data.PartyTeam;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collections;
import java.util.Date;

@Mixin(value = ServerQuestFile.class, remap = false)
public abstract class ServerQuestFileMixin {

    // Mixin 2：登录时按玩家取数据（原逻辑第一行改掉，其余照抄）
    @Overwrite(remap = false)
    public void playerLoggedIn(PlayerLoggedInAfterTeamEvent event) {
        ServerPlayer player = event.getPlayer();
        ServerQuestFile self = (ServerQuestFile) (Object) this;
        TeamData data = self.getOrCreateTeamData(player);
        data.getCanEdit(player);
        TeamSyncHandler.pushTeamStatus(player);

        new SyncQuestsMessage(self).sendTo(player);
        new SyncEditorPermissionMessage(PermissionsHelper.hasEditorPermission(player, false)).sendTo(player);
        player.inventoryMenu.addSlotListener(new FTBQuestsInventoryListener(player));

        if (!data.isLocked()) {
            self.withPlayerContext(player, () -> self.forAllQuests(quest -> {
                if (!data.isCompleted(quest) && quest.getProgressionMode() == ProgressionMode.FLEXIBLE && data.areDependenciesComplete(quest)) {
                    for (Task task : quest.getTasks()) {
                        if (!data.isCompleted(task) && data.getProgress(task) >= task.getMaxProgress()) {
                            data.markTaskCompleted(task);
                        }
                    }
                }
                if (!data.isCompleted(quest) && quest.isCompletedRaw(data)) {
                    quest.onCompleted(new QuestProgressEventData<>(new Date(), data, quest, data.getOnlineMembers(), Collections.singletonList(player)));
                }
                data.checkAutoCompletion(quest);
                if (data.canStartTasks(quest)) {
                    quest.getTasks().stream().filter(Task::checkOnLogin).forEach(task -> task.submitTask(data, player));
                }
            }));
        }
    }

    // Mixin 3：换队不再合并任何数据，只重新同步本人
    @Inject(method = "playerChangedTeam", at = @At("HEAD"), cancellable = true, remap = false)
    private void soloquests$playerChangedTeam(PlayerChangedTeamEvent event, CallbackInfo ci) {
        TeamData data = ((ServerQuestFile) (Object) this).getOrCreateTeamData(event.getPlayer());
        data.getCanEdit(event.getPlayer());
        TeamSyncHandler.pushTeamStatus(event.getPlayer());
        new SyncTeamDataMessage(data, true).sendTo(event.getPlayer());
        ci.cancel();
    }

    // Mixin 4：建队不再创建 party 档（避免空档被迁移逻辑误判）、不再复制创建者进度；个人队保留原版行为
    @Inject(method = "teamCreated", at = @At("HEAD"), cancellable = true, remap = false)
    private void soloquests$teamCreated(TeamCreatedEvent event, CallbackInfo ci) {
        if (event.getTeam() instanceof PartyTeam) {
            ci.cancel(); // 重键世界 party 档无意义，不创建
        }
    }

    // Mixin 5：队伍判定改为按玩家 UUID
    @Inject(method = "isPlayerOnTeam", at = @At("HEAD"), cancellable = true, remap = false)
    private void soloquests$isPlayerOnTeamByUuid(Player player, TeamData teamData, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(player.getUUID().equals(teamData.getTeamId()));
    }
}