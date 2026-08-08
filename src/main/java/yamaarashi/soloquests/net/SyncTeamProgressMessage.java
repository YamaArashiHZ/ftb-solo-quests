package yamaarashi.soloquests.net;

import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.BaseC2SMessage;
import dev.architectury.networking.simple.MessageType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import yamaarashi.soloquests.sync.TeamSyncHandler;

public class SyncTeamProgressMessage extends BaseC2SMessage {
    private final long questId;

    SyncTeamProgressMessage(FriendlyByteBuf buffer) {
        questId = buffer.readLong();
    }

    public SyncTeamProgressMessage(long id) {
        questId = id;
    }

    @Override
    public MessageType getType() {
        return SoloQuestsNetHandler.getSyncTeamProgress();
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeLong(questId);
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        ServerPlayer player = (ServerPlayer) context.getPlayer();
        TeamSyncHandler.handleSyncRequest(player, questId);
    }
}