package yamaarashi.soloquests.mixin;

import dev.ftb.mods.ftbquests.quest.BaseQuestFile;
import dev.ftb.mods.ftbquests.quest.TeamData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(value = BaseQuestFile.class, remap = false)
public abstract class BaseQuestFileMixin {
    @Inject(method = "getOrCreateTeamData(Lnet/minecraft/world/entity/Entity;)Ldev/ftb/mods/ftbquests/quest/TeamData;",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void soloquests$usePlayerId(Entity player, CallbackInfoReturnable<TeamData> cir) {
        cir.setReturnValue(((BaseQuestFile) (Object) this).getOrCreateTeamData(player.getUUID()));
    }

    // 1.21.1 新增入口：服务端按玩家 UUID 取档（原版按队伍解析，party 时返回 party 空档，
    // 导致客户端 selfTeamData 变成空档、完成任务/领奖/编辑模式全部失效）
    @Inject(method = "getTeamData(Lnet/minecraft/world/entity/player/Player;)Ljava/util/Optional;",
            at = @At("HEAD"), cancellable = true, remap = false)
    private void soloquests$teamDataForPlayer(Player player, CallbackInfoReturnable<Optional<TeamData>> cir) {
        cir.setReturnValue(Optional.of(((BaseQuestFile) (Object) this).getOrCreateTeamData(player.getUUID())));
    }
}
