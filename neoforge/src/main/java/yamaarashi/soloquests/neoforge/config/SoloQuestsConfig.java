package yamaarashi.soloquests.neoforge.config;

import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import yamaarashi.soloquests.config.SyncConfig;

// NeoForge 实现（fabric 侧另有实现）
public class SoloQuestsConfig implements SyncConfig {
    private static final ModConfigSpec SPEC;
    private static final ModConfigSpec.BooleanValue TEAM_SYNC_ENABLED;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        TEAM_SYNC_ENABLED = builder
                .comment("team sync feature master switch (enforced server-side; client button visibility follows server push)")
                .define("teamSyncEnabled", true);
        SPEC = builder.build();
    }

    public static final SoloQuestsConfig INSTANCE = new SoloQuestsConfig();

    private SoloQuestsConfig() {
    }

    @Override
    public boolean isTeamSyncEnabled() {
        return TEAM_SYNC_ENABLED.get();
    }

    public static void register(ModContainer modContainer) {
        modContainer.registerConfig(ModConfig.Type.SERVER, SPEC);
    }
}
