package yamaarashi.soloquests.client.gui;

import dev.architectury.networking.NetworkManager;
import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.input.MouseButton;
import dev.ftb.mods.ftbquests.client.gui.quests.TabButton;
import dev.ftb.mods.ftbquests.quest.theme.property.ThemeProperties;
import net.minecraft.network.chat.Component;
import yamaarashi.soloquests.client.TeamSyncClientCache;
import yamaarashi.soloquests.net.SyncAllTeamProgressMessage;

public class TeamSyncAllButton extends TabButton {
    public TeamSyncAllButton(Panel panel) {
        super(panel, Component.translatable("ftb_solo_quests.gui.team_sync_all.tooltip"),
                ThemeProperties.RELOAD_ICON.get());
    }

    @Override
    public boolean shouldDraw() {
        return TeamSyncClientCache.isSyncEnabled() && TeamSyncClientCache.isInParty();
    }

    @Override
    public void onClicked(MouseButton button) {
        playClickSound();
        NetworkManager.sendToServer(new SyncAllTeamProgressMessage());
    }
}
