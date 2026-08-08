package yamaarashi.soloquests.net;

import dev.architectury.networking.simple.MessageType;
import dev.architectury.networking.simple.SimpleNetworkManager;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod.EventBusSubscriber(modid = "ftb_solo_quests", bus = Mod.EventBusSubscriber.Bus.MOD)
public class SoloQuestsNetHandler {
    private static final SimpleNetworkManager NET = SimpleNetworkManager.create("ftb_solo_quests");

    private static MessageType syncTeamProgress;
    private static MessageType syncAllTeamProgress;
    private static MessageType teamProgressStatus;
    private static MessageType teamQuestStatus;

    @SubscribeEvent
    public static void onCommonSetup(FMLCommonSetupEvent event) {
        syncTeamProgress = NET.registerC2S("sync_team_progress", SyncTeamProgressMessage::new);
        syncAllTeamProgress = NET.registerC2S("sync_all_team_progress", SyncAllTeamProgressMessage::new);
        teamProgressStatus = NET.registerS2C("team_progress_status", TeamProgressStatusMessage::new);
        teamQuestStatus = NET.registerS2C("team_quest_status", TeamQuestStatusMessage::new);
    }

    public static MessageType getSyncTeamProgress() {
        return syncTeamProgress;
    }

    public static MessageType getSyncAllTeamProgress() {
        return syncAllTeamProgress;
    }

    public static MessageType getTeamProgressStatus() {
        return teamProgressStatus;
    }

    public static MessageType getTeamQuestStatus() {
        return teamQuestStatus;
    }
}
