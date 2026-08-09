package yamaarashi.soloquests.config;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;

// Forge 实现（1.21.1 迁往 neoforge 模块）
public class SoloQuestsConfig implements SyncConfig {
    private static final ForgeConfigSpec SPEC;
    private static final ForgeConfigSpec.BooleanValue TEAM_SYNC_ENABLED;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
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

    public static void register() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, SPEC);
    }
}
