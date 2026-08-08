package yamaarashi.soloquests.migration;

import com.mojang.util.UUIDTypeAdapter;
import dev.ftb.mods.ftblibrary.snbt.SNBT;
import dev.ftb.mods.ftblibrary.snbt.SNBTCompoundTag;
import dev.ftb.mods.ftbquests.quest.ServerQuestFile;
import dev.ftb.mods.ftbteams.api.FTBTeamsAPI;
import dev.ftb.mods.ftbteams.data.PartyTeam;
import com.mojang.logging.LogUtils;
import net.minecraft.server.MinecraftServer;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

public class MigrationManager {

    private static final Logger LOGGER = LogUtils.getLogger();

    // 迁移入口：服务器启动完成后调用（ServerStartingEvent）
    public static void runMigration(MinecraftServer server) {
        Path questDataDir = server.getWorldPath(ServerQuestFile.FTBQUESTS_DATA);

        if (!Files.exists(questDataDir)) {
            return;
        }

        // 1. 扫描候选 party 档（逐文件隔离异常，一个损坏档不中断其余）
        List<Path> partyFiles = new ArrayList<>();
        try (Stream<Path> stream = Files.list(questDataDir)) {
            stream.filter(p -> p.getFileName().toString().contains("-") && p.getFileName().toString().endsWith(".snbt"))
                    .forEach(path -> {
                        try {
                            SNBTCompoundTag nbt = SNBT.read(path);
                            if (nbt == null) {
                                LOGGER.warn("迁移：跳过无法解析的档 {}", path.getFileName());
                                return;
                            }
                            UUID uuid = UUIDTypeAdapter.fromString(nbt.getString("uuid"));
                            FTBTeamsAPI.api().getManager().getTeamByID(uuid).ifPresentOrElse(team -> {
                                if (team instanceof PartyTeam) {
                                    partyFiles.add(path);
                                }
                                // PlayerTeam 跳过（本就是个人档）
                            }, () -> LOGGER.info("迁移：跳过孤儿档 {}", path.getFileName()));
                        } catch (Exception e) {
                            LOGGER.error("迁移：扫描档 {} 失败，已跳过（不影响其他档）", path.getFileName(), e);
                        }
                    });
        } catch (IOException e) {
            LOGGER.error("迁移：扫描任务档目录失败，本次迁移中止", e);
            return;
        }

        // 2. 无 party 档 → 不备份、不迁移
        if (partyFiles.isEmpty()) {
            LOGGER.info("迁移：未发现需要迁移的 party 档，跳过备份与迁移");
            return;
        }

        // 3. 备份整个 ftbquests 目录（仅此时）
        Path backupDir = backupDirectory(questDataDir);

        // 4. 逐档迁移（再次隔离异常）
        for (Path path : partyFiles) {
            try {
                SNBTCompoundTag nbt = SNBT.read(path);
                if (nbt != null) {
                    UUID uuid = UUIDTypeAdapter.fromString(nbt.getString("uuid"));
                    FTBTeamsAPI.api().getManager().getTeamByID(uuid)
                            .filter(PartyTeam.class::isInstance)
                            .map(PartyTeam.class::cast)
                            .ifPresent(party -> migratePartyData(questDataDir, path, party, nbt));
                }
            } catch (Exception e) {
                LOGGER.error("迁移：档 {} 迁移失败，已跳过", path.getFileName(), e);
            }
        }
    }

    private static Path backupDirectory(Path questDataDir) {
        Path backupDir = questDataDir.resolveSibling(questDataDir.getFileName() + "_backup_" + System.currentTimeMillis());
        try {
            Files.walk(questDataDir).forEach(src -> {
                try {
                    Path dst = backupDir.resolve(questDataDir.relativize(src));
                    if (Files.isDirectory(src)) {
                        Files.createDirectories(dst);
                    } else {
                        Files.copy(src, dst);
                    }
                } catch (IOException e) {
                    LOGGER.error("迁移：备份文件失败 {}", src, e);
                }
            });
        } catch (IOException e) {
            LOGGER.error("迁移：备份目录失败", e);
        }
        LOGGER.info("迁移：已备份到 {}", backupDir);
        return backupDir;
    }

    private static void migratePartyData(Path questDataDir, Path partyPath, PartyTeam party, SNBTCompoundTag partyNbt) {
        for (UUID memberId : party.getMembers()) {
            String memberKey = UUIDTypeAdapter.fromUUID(memberId);
            Path memberPath = questDataDir.resolve(memberId.toString() + ".snbt");
            SNBTCompoundTag memberNbt = Files.exists(memberPath) ? SNBT.read(memberPath) : new SNBTCompoundTag();

            memberNbt.putInt("version", partyNbt.getInt("version"));
            memberNbt.putString("uuid", memberKey);
            memberNbt.putString("name", FTBTeamsAPI.api().getManager().getPlayerTeamForPlayerID(memberId)
                    .map(team -> team.getShortName()).orElse(memberId.toString()));
            memberNbt.putBoolean("lock", partyNbt.getBoolean("lock"));
            memberNbt.putBoolean("rewards_blocked", partyNbt.getBoolean("rewards_blocked"));

            // 进度/时间：两档合并，进度取最大、时间戳取最早
            mergeLongMap(memberNbt, partyNbt, "task_progress", true);
            mergeLongMap(memberNbt, partyNbt, "started", false);
            mergeLongMap(memberNbt, partyNbt, "completed", false);
            mergeLongMap(memberNbt, partyNbt, "repeatable", false);
            memberNbt.put("completion_count", partyNbt.getCompound("completion_count").copy());

            // claimed_rewards：只保留本成员条目（两档都过滤）
            SNBTCompoundTag memberClaims = new SNBTCompoundTag();
            partyNbt.getCompound("claimed_rewards").getAllKeys().forEach(key -> {
                if (key.startsWith(memberKey)) {
                    memberClaims.putLong(key, partyNbt.getCompound("claimed_rewards").getLong(key));
                }
            });
            if (memberNbt.contains("claimed_rewards")) {
                memberNbt.getCompound("claimed_rewards").getAllKeys().forEach(key -> {
                    if (key.startsWith(memberKey)) {
                        memberClaims.putLong(key, memberNbt.getCompound("claimed_rewards").getLong(key));
                    }
                });
            }
            memberNbt.put("claimed_rewards", memberClaims);

            // player_data：只保留本成员条目
            SNBTCompoundTag memberPpd = new SNBTCompoundTag();
            if (memberNbt.contains("player_data")) {
                memberNbt.getCompound("player_data").getAllKeys().forEach(key -> {
                    if (key.equals(memberKey)) memberPpd.put(key, memberNbt.getCompound("player_data").get(key));
                });
            }
            partyNbt.getCompound("player_data").getAllKeys().forEach(key -> {
                if (key.equals(memberKey)) memberPpd.put(key, partyNbt.getCompound("player_data").get(key));
            });
            memberNbt.put("player_data", memberPpd);

            if (!SNBT.write(memberPath, memberNbt)) {
                LOGGER.error("迁移：写入成员档失败 {}", memberPath.getFileName());
            }
            LOGGER.info("迁移：已合并 party 进度到 {}", memberId);
        }

        try {
            Files.move(partyPath, partyPath.resolveSibling(partyPath.getFileName() + ".migrated"));
            LOGGER.info("迁移：party 档已标记 {}", partyPath.getFileName());
        } catch (IOException e) {
            LOGGER.error("迁移：标记 party 档失败 {}", partyPath.getFileName(), e);
        }
    }

    private static void mergeLongMap(SNBTCompoundTag memberNbt, SNBTCompoundTag partyNbt, String key, boolean takeMax) {
        SNBTCompoundTag result = memberNbt.contains(key) ? memberNbt.getCompound(key) : new SNBTCompoundTag();
        SNBTCompoundTag partyMap = partyNbt.getCompound(key);
        for (String k : partyMap.getAllKeys()) {
            long partyVal = partyMap.getLong(k);
            if (!result.contains(k) || (takeMax ? partyVal > result.getLong(k) : partyVal < result.getLong(k))) {
                result.putLong(k, partyVal);
            }
        }
        memberNbt.put(key, result);
    }
}
