package yamaarashi.soloquests.net;

import dev.architectury.networking.NetworkManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import yamaarashi.soloquests.sync.TeamSyncHandler;

public record SyncTeamProgressMessage(long questId) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SyncTeamProgressMessage> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("ftb_solo_quests", "sync_team_progress"));

    public static final StreamCodec<FriendlyByteBuf, SyncTeamProgressMessage> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_LONG, SyncTeamProgressMessage::questId, SyncTeamProgressMessage::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncTeamProgressMessage message, NetworkManager.PacketContext context) {
        context.queue(() -> TeamSyncHandler.handleSyncRequest((ServerPlayer) context.getPlayer(), message.questId));
    }
}
