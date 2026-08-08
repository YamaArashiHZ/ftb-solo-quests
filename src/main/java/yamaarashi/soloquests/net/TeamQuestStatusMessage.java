package yamaarashi.soloquests.net;

import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.BaseS2CMessage;
import dev.architectury.networking.simple.MessageType;
import net.minecraft.network.FriendlyByteBuf;
import yamaarashi.soloquests.client.TeamSyncClientCache;

public class TeamQuestStatusMessage extends BaseS2CMessage {
    private final long questId;
    private final boolean completed;

    TeamQuestStatusMessage(FriendlyByteBuf buffer) {
        questId = buffer.readLong();
        completed = buffer.readBoolean();
    }

    public TeamQuestStatusMessage(long questId, boolean completed) {
        this.questId = questId;
        this.completed = completed;
    }

    @Override
    public MessageType getType() {
        return SoloQuestsNetHandler.getTeamQuestStatus();
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeLong(questId);
        buffer.writeBoolean(completed);
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        TeamSyncClientCache.updateSingle(questId, completed);
    }
}
