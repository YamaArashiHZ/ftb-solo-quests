package yamaarashi.soloquests.client.gui;

import dev.architectury.networking.NetworkManager;
import dev.ftb.mods.ftblibrary.icon.Icon;
import dev.ftb.mods.ftblibrary.icon.Icons;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.SimpleTextButton;
import dev.ftb.mods.ftblibrary.ui.Theme;
import dev.ftb.mods.ftblibrary.ui.input.MouseButton;
import dev.ftb.mods.ftblibrary.util.TooltipList;
import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.quest.Quest;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import yamaarashi.soloquests.client.TeamSyncClientCache;
import yamaarashi.soloquests.net.SyncTeamProgressMessage;

public class TeamSyncButton extends SimpleTextButton {
    private final Quest quest;

    public TeamSyncButton(Panel panel, Quest q) {
        super(panel, Component.literal(""), Icons.ACCEPT_GRAY);
        this.quest = q;
    }

    // 不在队伍 或 本人已完成 或 服务端禁用 → 不显示
    @Override
    public boolean shouldDraw() {
        return TeamSyncClientCache.isSyncEnabled()
                && TeamSyncClientCache.isInParty()
                && !ClientQuestFile.INSTANCE.selfTeamData.isCompleted(quest);
    }

    @Override
    public void draw(GuiGraphics graphics, Theme theme, int x, int y, int w, int h) {
        Icon icon = TeamSyncClientCache.isTeamCompleted(quest.id) ? Icons.ACCEPT : Icons.REMOVE_GRAY;
        icon.draw(graphics, x + 1, y + 1, w - 2, h - 2);
    }

    @Override
    public void onClicked(MouseButton button) {
        playClickSound();
        NetworkManager.sendToServer(new SyncTeamProgressMessage(quest.id));
    }

    @Override
    public void addMouseOverText(TooltipList list) {
        if (!shouldDraw()) {
            return;
        }
        list.add(Component.translatable(TeamSyncClientCache.isTeamCompleted(quest.id)
                ? "ftb_solo_quests.gui.team_sync.tooltip.sync_available"
                : "ftb_solo_quests.gui.team_sync.tooltip.no_sync_available"));
    }
}
