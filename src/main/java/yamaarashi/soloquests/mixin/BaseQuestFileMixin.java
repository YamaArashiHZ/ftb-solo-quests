package yamaarashi.soloquests.mixin;

import dev.ftb.mods.ftbquests.quest.BaseQuestFile;
import dev.ftb.mods.ftbquests.quest.TeamData;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BaseQuestFile.class)
public abstract class BaseQuestFileMixin {
    @Inject(method = "getOrCreateTeamData(Lnet/minecraft/world/entity/Entity;)Ldev/ftb/mods/ftbquests/quest/TeamData;",
            at = @At("HEAD"), cancellable = true)
    private void soloquests$usePlayerId(Entity player, CallbackInfoReturnable<TeamData> cir) {
        cir.setReturnValue(((BaseQuestFile) (Object) this).getOrCreateTeamData(player.getUUID()));
    }
}