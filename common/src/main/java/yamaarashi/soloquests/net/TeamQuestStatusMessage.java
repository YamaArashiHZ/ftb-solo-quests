package yamaarashi.soloquests.net;

import dev.architectury.networking.NetworkManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import yamaarashi.soloquests.client.TeamSyncClientCache;

public record TeamQuestStatusMessage(long questId, boolean completed) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<TeamQuestStatusMessage> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("ftb_solo_quests", "team_quest_status"));

    public static final StreamCodec<FriendlyByteBuf, TeamQuestStatusMessage> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.VAR_LONG, TeamQuestStatusMessage::questId,
                    ByteBufCodecs.BOOL, TeamQuestStatusMessage::completed, TeamQuestStatusMessage::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(TeamQuestStatusMessage message, NetworkManager.PacketContext context) {
        TeamSyncClientCache.updateSingle(message.questId, message.completed);
    }
}
