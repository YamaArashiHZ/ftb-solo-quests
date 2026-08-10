package yamaarashi.soloquests.neoforge;

import com.mojang.logging.LogUtils;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import org.slf4j.Logger;
import yamaarashi.soloquests.config.SyncConfigHolder;
import yamaarashi.soloquests.migration.MigrationManager;
import yamaarashi.soloquests.net.SoloQuestsNetHandler;
import yamaarashi.soloquests.neoforge.client.ClientEvents;
import yamaarashi.soloquests.neoforge.command.SoloQuestsCommands;
import yamaarashi.soloquests.neoforge.config.SoloQuestsConfig;
import yamaarashi.soloquests.sync.TeamSyncHandler;

@Mod("ftb_solo_quests")
public class SoloQuests {
    private static final Logger LOGGER = LogUtils.getLogger();

    public SoloQuests(IEventBus modBus, ModContainer modContainer) {
        LOGGER.info("[ftb-solo-quests] mod loaded!");
        SoloQuestsConfig.register(modContainer);
        SyncConfigHolder.set(SoloQuestsConfig.INSTANCE);
        SoloQuestsNetHandler.registerMessages();
        TeamSyncHandler.registerEvents();
        NeoForge.EVENT_BUS.addListener(SoloQuests::onServerStarting);
        NeoForge.EVENT_BUS.addListener(SoloQuestsCommands::onRegisterCommands);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            NeoForge.EVENT_BUS.addListener(ClientEvents::onLoggingOut);
        }
    }

    public static void onServerStarting(ServerStartingEvent event) {
        LOGGER.info("[ftb-solo-quests] Server starting, checking migration...");
        MigrationManager.runMigration(event.getServer());
    }
}
