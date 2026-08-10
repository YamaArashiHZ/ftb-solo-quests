package yamaarashi.soloquests.net;

import dev.ftb.mods.ftblibrary.util.NetworkHelper;

// 消息注册（common，平台入口调用）：C2S 由服务端侧处理，S2C 由客户端侧处理
public final class SoloQuestsNetHandler {
    private SoloQuestsNetHandler() {
    }

    public static void registerMessages() {
        NetworkHelper.registerC2S(SyncTeamProgressMessage.TYPE, SyncTeamProgressMessage.STREAM_CODEC, SyncTeamProgressMessage::handle);
        NetworkHelper.registerC2S(SyncAllTeamProgressMessage.TYPE, SyncAllTeamProgressMessage.STREAM_CODEC, SyncAllTeamProgressMessage::handle);
        NetworkHelper.registerS2C(TeamProgressStatusMessage.TYPE, TeamProgressStatusMessage.STREAM_CODEC, TeamProgressStatusMessage::handle);
        NetworkHelper.registerS2C(TeamQuestStatusMessage.TYPE, TeamQuestStatusMessage.STREAM_CODEC, TeamQuestStatusMessage::handle);
    }
}
