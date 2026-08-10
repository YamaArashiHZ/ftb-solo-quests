package yamaarashi.soloquests.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import yamaarashi.soloquests.client.TeamSyncClientCache;

public class SoloQuestsFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> TeamSyncClientCache.reset());
    }
}
