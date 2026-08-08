package yamaarashi.soloquests.client.gui;

import dev.ftb.mods.ftblibrary.ui.Panel;
import dev.ftb.mods.ftblibrary.ui.input.MouseButton;
import dev.ftb.mods.ftbquests.client.ClientQuestFile;
import dev.ftb.mods.ftbquests.client.gui.quests.TabButton;
import dev.ftb.mods.ftbquests.quest.theme.property.ThemeProperties;
import net.minecraft.network.chat.Component;
import yamaarashi.soloquests.client.TeamSyncClientCache;
import yamaarashi.soloquests.net.SyncTeamProgressMessage;

public class TeamSyncAllButton extends TabButton {
    public TeamSyncAllButton(Panel panel) {
        super(panel, Component.translatable("ftb_solo_quests.gui.team_sync_all.tooltip"),
                ThemeProperties.RELOAD_ICON.get());
    }

    @Override
    public boolean shouldDraw() {
        return TeamSyncClientCache.isInParty();
    }

    @Override
    public void onClicked(MouseButton button) {
        playClickSound();
        ClientQuestFile.INSTANCE.forAllChapters(chapter -> chapter.getQuests().forEach(quest -> {
            if (!ClientQuestFile.INSTANCE.selfTeamData.isCompleted(quest)) {
                new SyncTeamProgressMessage(quest.id).sendToServer();
            }
        }));
    }
}
