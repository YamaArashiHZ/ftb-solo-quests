package yamaarashi.soloquests.net;

import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.BaseC2SMessage;
import dev.architectury.networking.simple.MessageType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import yamaarashi.soloquests.sync.TeamSyncHandler;

public class SyncAllTeamProgressMessage extends BaseC2SMessage {
    SyncAllTeamProgressMessage(FriendlyByteBuf buffer) {
    }

    public SyncAllTeamProgressMessage() {
    }

    @Override
    public MessageType getType() {
        return SoloQuestsNetHandler.getSyncAllTeamProgress();
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        ServerPlayer player = (ServerPlayer) context.getPlayer();
        TeamSyncHandler.handleSyncAllRequest(player);
    }
}
