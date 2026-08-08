package yamaarashi.soloquests.net;

import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.BaseS2CMessage;
import dev.architectury.networking.simple.MessageType;
import net.minecraft.network.FriendlyByteBuf;
import yamaarashi.soloquests.client.TeamSyncClientCache;

import java.util.HashSet;
import java.util.Set;

public class TeamProgressStatusMessage extends BaseS2CMessage {
    private final Set<Long> teamCompleted;
    private final boolean inParty;
    private final boolean syncEnabled;

    TeamProgressStatusMessage(FriendlyByteBuf buffer) {
        int size = buffer.readVarInt();
        teamCompleted = new HashSet<>();
        for (int i = 0; i < size; i++) {
            teamCompleted.add(buffer.readLong());
        }
        inParty = buffer.readBoolean();
        syncEnabled = buffer.readBoolean();
    }

    public TeamProgressStatusMessage(Set<Long> completed, boolean party, boolean syncEnabled) {
        teamCompleted = completed;
        inParty = party;
        this.syncEnabled = syncEnabled;
    }

    @Override
    public MessageType getType() {
        return SoloQuestsNetHandler.getTeamProgressStatus();
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(teamCompleted.size());
        for (long id : teamCompleted) {
            buffer.writeLong(id);
        }
        buffer.writeBoolean(inParty);
        buffer.writeBoolean(syncEnabled);
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        TeamSyncClientCache.update(teamCompleted, inParty, syncEnabled);
    }
}
