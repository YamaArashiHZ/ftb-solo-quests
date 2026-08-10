package yamaarashi.soloquests.neoforge.client;

import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import yamaarashi.soloquests.client.TeamSyncClientCache;

public class ClientEvents {

    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        TeamSyncClientCache.reset();
    }
}
