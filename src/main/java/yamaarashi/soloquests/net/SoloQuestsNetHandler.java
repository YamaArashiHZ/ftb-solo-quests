package yamaarashi.soloquests.net;

import dev.architectury.networking.simple.MessageType;
import dev.architectury.networking.simple.SimpleNetworkManager;

public interface SoloQuestsNetHandler {
    SimpleNetworkManager NET = SimpleNetworkManager.create("ftb_solo_quests");

    MessageType SYNC_TEAM_PROGRESS = NET.registerC2S("sync_team_progress", SyncTeamProgressMessage::new);
    MessageType TEAM_PROGRESS_STATUS = NET.registerS2C("team_progress_status", TeamProgressStatusMessage::new);
}