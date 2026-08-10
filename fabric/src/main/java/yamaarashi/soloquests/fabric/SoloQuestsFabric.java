package yamaarashi.soloquests.fabric;

import com.mojang.logging.LogUtils;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import org.slf4j.Logger;
import yamaarashi.soloquests.config.SyncConfigHolder;
import yamaarashi.soloquests.fabric.command.FabricSoloQuestsCommands;
import yamaarashi.soloquests.fabric.config.FabricSoloQuestsConfig;
import yamaarashi.soloquests.migration.MigrationManager;
import yamaarashi.soloquests.net.SoloQuestsNetHandler;
import yamaarashi.soloquests.sync.TeamSyncHandler;

public class SoloQuestsFabric implements ModInitializer {
    private static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public void onInitialize() {
        LOGGER.info("[ftb-solo-quests] mod loaded!");
        SyncConfigHolder.set(FabricSoloQuestsConfig.INSTANCE);
        SoloQuestsNetHandler.registerMessages();
        TeamSyncHandler.registerEvents();
        ServerLifecycleEvents.SERVER_STARTING.register(server -> {
            LOGGER.info("[ftb-solo-quests] Server starting, checking migration...");
            MigrationManager.runMigration(server);
        });
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                FabricSoloQuestsCommands.register(dispatcher));
    }
}
