package yamaarashi.soloquests.mixin;

import dev.ftb.mods.ftblibrary.ui.TextField;
import dev.ftb.mods.ftblibrary.ui.Widget;
import dev.ftb.mods.ftbquests.client.gui.quests.ViewQuestPanel;
import dev.ftb.mods.ftbquests.quest.Quest;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import yamaarashi.soloquests.client.gui.TeamSyncButton;

@Mixin(value = ViewQuestPanel.class, remap = false)
public abstract class ViewQuestPanelMixin {
    @Shadow(remap = false)
    private Quest quest;

    @Shadow(remap = false)
    private TextField titleField;

    @Inject(method = "addWidgets", at = @At("RETURN"), remap = false)
    private void soloquests$addTeamSyncButton(CallbackInfo ci) {
        ViewQuestPanel self = (ViewQuestPanel) (Object) this;
        if (quest == null) return;

        int size = 12;
        // 与 addWidgets 相同的 iconSize 公式（titleField 实际是 QuestDescriptionField，父类引用即可）
        int iconSize = Math.min(16, titleField.height + 2);

        // 默认：紧贴 pin 左侧（pin 左端 = w - iconSize*2 - 4，2px 间距）
        int x = self.getWidth() - iconSize * 2 - 4 - 2 - size;

        // 原生 ViewQuestLinksButton 是 private 内部类，用类名匹配；
        // 有链接任务时它渲染并占位（w - iconSize*3 - 4），此时让位到其左侧，保持标题栏按钮链连续
        // 原生 ViewQuestLinksButton 是 private 内部类，无法直接引用，只能按类名匹配；
        // FTB Quests 升级若改名，匹配不到则按钮退回默认位置（pin 左侧），不影响功能
        for (Widget w : self.getWidgets()) {
            if (w.getClass().getSimpleName().equals("ViewQuestLinksButton")) {
                if (w.shouldDraw()) {
                    x = w.posX - 2 - size;
                }
                break;
            }
        }

        TeamSyncButton button = new TeamSyncButton(self, quest);
        self.add(button);
        button.setPosAndSize(x, 3, size, size);
    }
}
