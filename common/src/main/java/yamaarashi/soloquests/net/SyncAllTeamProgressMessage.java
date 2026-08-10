package yamaarashi.soloquests.net;

import dev.architectury.networking.NetworkManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import yamaarashi.soloquests.sync.TeamSyncHandler;

public record SyncAllTeamProgressMessage() implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<SyncAllTeamProgressMessage> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("ftb_solo_quests", "sync_all_team_progress"));

    public static final StreamCodec<FriendlyByteBuf, SyncAllTeamProgressMessage> STREAM_CODEC =
            StreamCodec.unit(new SyncAllTeamProgressMessage());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SyncAllTeamProgressMessage message, NetworkManager.PacketContext context) {
        context.queue(() -> TeamSyncHandler.handleSyncAllRequest((ServerPlayer) context.getPlayer()));
    }
}
