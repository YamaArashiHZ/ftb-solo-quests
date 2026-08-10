package yamaarashi.soloquests.mixin;

import dev.ftb.mods.ftblibrary.util.NetworkHelper;
import dev.ftb.mods.ftbquests.net.SyncTeamDataMessage;
import dev.ftb.mods.ftbquests.quest.ServerQuestFile;
import dev.ftb.mods.ftbquests.quest.TeamData;
import dev.ftb.mods.ftbteams.api.Team;
import dev.ftb.mods.ftbteams.api.event.PlayerChangedTeamEvent;
import dev.ftb.mods.ftbteams.api.event.PlayerLoggedInAfterTeamEvent;
import dev.ftb.mods.ftbteams.api.event.TeamCreatedEvent;
import dev.ftb.mods.ftbteams.data.PartyTeam;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import yamaarashi.soloquests.sync.TeamSyncHandler;

@Mixin(value = ServerQuestFile.class, remap = false)
public abstract class ServerQuestFileMixin {

    // 登录时按玩家 UUID 取档 + 推同步状态。
    // 上游 body 原样保留（零拷贝）：HEAD 只推状态，@Redirect 仅把 getOrCreateTeamData(Team) 拦截为按玩家取档
    @Unique
    private ServerPlayer soloquests$loggedInPlayer;

    @Inject(method = "playerLoggedIn", at = @At("HEAD"), remap = false)
    private void soloquests$pushTeamStatus(PlayerLoggedInAfterTeamEvent event, CallbackInfo ci) {
        soloquests$loggedInPlayer = event.getPlayer();
        TeamSyncHandler.pushTeamStatus(event.getPlayer());
    }

    // 上游第一行 getOrCreateTeamData(event.getTeam()) 会为 party 创建队伍 UUID 空档，改为玩家 UUID
    // target owner 必须是字节码常量池里的 ServerQuestFile（编译期 this 类型），mixin 不做继承解析
    @Redirect(method = "playerLoggedIn", at = @At(value = "INVOKE",
            target = "Ldev/ftb/mods/ftbquests/quest/ServerQuestFile;getOrCreateTeamData(Ldev/ftb/mods/ftbteams/api/Team;)Ldev/ftb/mods/ftbquests/quest/TeamData;"),
            remap = false)
    private TeamData soloquests$teamDataForPlayer(ServerQuestFile self, Team team) {
        return self.getOrCreateTeamData(soloquests$loggedInPlayer.getUUID());
    }

    // 换队不再合并任何数据；向新旧队伍所有在线成员推送状态
    // （新成员入队前完成的进度不触发任务完成事件，需广播刷新旧成员视图；离队同理）
    @Inject(method = "playerChangedTeam", at = @At("HEAD"), cancellable = true, remap = false)
    private void soloquests$playerChangedTeam(PlayerChangedTeamEvent event, CallbackInfo ci) {
        TeamData data = ((ServerQuestFile) (Object) this).getOrCreateTeamData(event.getPlayer());
        data.getCanEdit(event.getPlayer());
        event.getPreviousTeam().ifPresent(TeamSyncHandler::pushTeamStatusToMembers);
        TeamSyncHandler.pushTeamStatusToMembers(event.getTeam());
        NetworkHelper.sendTo(event.getPlayer(), new SyncTeamDataMessage(data));
        ci.cancel();
    }

    // 建队不再创建 party 档（避免空档被迁移逻辑误判）、不再复制创建者进度；个人队保留原版行为
    @Inject(method = "teamCreated", at = @At("HEAD"), cancellable = true, remap = false)
    private void soloquests$teamCreated(TeamCreatedEvent event, CallbackInfo ci) {
        if (event.getTeam() instanceof PartyTeam) {
            ci.cancel(); // 重键世界 party 档无意义，不创建
        }
    }

    // 队伍判定改为按玩家 UUID
    @Inject(method = "isPlayerOnTeam", at = @At("HEAD"), cancellable = true, remap = false)
    private void soloquests$isPlayerOnTeamByUuid(Player player, TeamData teamData, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(player.getUUID().equals(teamData.getTeamId()));
    }
}
