package yamaarashi.soloquests.mixin;

import dev.ftb.mods.ftbquests.client.gui.quests.OtherButtonsPanelTop;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yamaarashi.soloquests.client.gui.TeamSyncAllButton;

@Mixin(value = OtherButtonsPanelTop.class, remap = false)
public abstract class OtherButtonsPanelTopMixin {
    @Inject(method = "addWidgets", at = @At("RETURN"), remap = false)
    private void soloquests$addTeamSyncAllButton(CallbackInfo ci) {
        OtherButtonsPanelTop self = (OtherButtonsPanelTop) (Object) this;
        self.add(new TeamSyncAllButton(self));
    }
}
