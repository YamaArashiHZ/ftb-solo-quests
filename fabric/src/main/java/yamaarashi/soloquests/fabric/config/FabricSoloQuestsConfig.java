package yamaarashi.soloquests.fabric.config;

import net.fabricmc.loader.api.FabricLoader;
import yamaarashi.soloquests.config.SyncConfig;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

// Fabric 实现：轻量 TOML（config/ftb-solo-quests.toml），无新依赖
public class FabricSoloQuestsConfig implements SyncConfig {
    public static final FabricSoloQuestsConfig INSTANCE = new FabricSoloQuestsConfig();

    private final Path file;
    private boolean teamSyncEnabled = true;

    private FabricSoloQuestsConfig() {
        file = FabricLoader.getInstance().getConfigDir().resolve("ftb-solo-quests.toml");
        load();
    }

    private void load() {
        if (Files.exists(file)) {
            try {
                for (String line : Files.readAllLines(file)) {
                    if (line.startsWith("teamSyncEnabled=")) {
                        teamSyncEnabled = Boolean.parseBoolean(line.substring("teamSyncEnabled=".length()).trim());
                    }
                }
            } catch (IOException e) {
                teamSyncEnabled = true;
            }
        } else {
            save();
        }
    }

    private void save() {
        try {
            Files.createDirectories(file.getParent());
            Files.writeString(file, "teamSyncEnabled=" + teamSyncEnabled + "\n");
        } catch (IOException ignored) {
        }
    }

    @Override
    public boolean isTeamSyncEnabled() {
        return teamSyncEnabled;
    }
}
