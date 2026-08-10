package yamaarashi.soloquests.net;

import dev.architectury.networking.NetworkManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import yamaarashi.soloquests.client.TeamSyncClientCache;

import java.util.HashSet;
import java.util.Set;

public record TeamProgressStatusMessage(Set<Long> teamCompleted, boolean inParty, boolean syncEnabled) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<TeamProgressStatusMessage> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("ftb_solo_quests", "team_progress_status"));

    public static final StreamCodec<FriendlyByteBuf, TeamProgressStatusMessage> STREAM_CODEC = StreamCodec.of(
            (buf, message) -> {
                buf.writeVarInt(message.teamCompleted.size());
                for (long id : message.teamCompleted) {
                    buf.writeLong(id);
                }
                buf.writeBoolean(message.inParty);
                buf.writeBoolean(message.syncEnabled);
            },
            buf -> {
                int size = buf.readVarInt();
                Set<Long> completed = new HashSet<>();
                for (int i = 0; i < size; i++) {
                    completed.add(buf.readLong());
                }
                return new TeamProgressStatusMessage(completed, buf.readBoolean(), buf.readBoolean());
            }
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(TeamProgressStatusMessage message, NetworkManager.PacketContext context) {
        TeamSyncClientCache.update(message.teamCompleted, message.inParty, message.syncEnabled);
    }
}
