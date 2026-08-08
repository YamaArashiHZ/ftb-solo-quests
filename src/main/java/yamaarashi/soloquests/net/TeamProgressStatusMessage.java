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

    TeamProgressStatusMessage(FriendlyByteBuf buffer) {
        int size = buffer.readVarInt();
        teamCompleted = new HashSet<>();
        for (int i = 0; i < size; i++) {
            teamCompleted.add(buffer.readLong());
        }
        inParty = buffer.readBoolean();
    }

    public TeamProgressStatusMessage(Set<Long> completed, boolean party) {
        teamCompleted = completed;
        inParty = party;
    }

    @Override
    public MessageType getType() {
        return SoloQuestsNetHandler.TEAM_PROGRESS_STATUS;
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeVarInt(teamCompleted.size());
        for (long id : teamCompleted) {
            buffer.writeLong(id);
        }
        buffer.writeBoolean(inParty);
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        TeamSyncClientCache.update(teamCompleted, inParty);
    }
}