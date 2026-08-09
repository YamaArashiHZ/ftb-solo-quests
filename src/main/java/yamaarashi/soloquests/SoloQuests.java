package yamaarashi.soloquests;

import com.mojang.logging.LogUtils;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

import yamaarashi.soloquests.config.SoloQuestsConfig;
import yamaarashi.soloquests.config.SyncConfigHolder;
import yamaarashi.soloquests.migration.MigrationManager;
import yamaarashi.soloquests.sync.TeamSyncHandler;

@Mod("ftb_solo_quests")
public class SoloQuests {
    private static final Logger LOGGER = LogUtils.getLogger();

    public SoloQuests() {
        LOGGER.info("[ftb-solo-quests] mod loaded!");
        SoloQuestsConfig.register();
        SyncConfigHolder.set(SoloQuestsConfig.INSTANCE);
        MinecraftForge.EVENT_BUS.register(SoloQuests.class);
        TeamSyncHandler.registerEvents();
    }

    @SubscribeEvent
    public static void onServerStarting(ServerStartingEvent event) {
        LOGGER.info("[ftb-solo-quests] Server starting, checking migration...");
        MigrationManager.runMigration(event.getServer());
    }
}