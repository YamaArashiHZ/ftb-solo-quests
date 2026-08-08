package yamaarashi.soloquests.command;

import com.mojang.brigadier.CommandDispatcher;
import dev.ftb.mods.ftbquests.quest.ServerQuestFile;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import yamaarashi.soloquests.migration.MigrationManager;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

@Mod.EventBusSubscriber(modid = "ftb_solo_quests")
public class SoloQuestsCommands {

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("soloquests")
                .requires(src -> src.hasPermission(2))
                .then(Commands.literal("migrate").executes(ctx -> {
                    MigrationManager.runMigration(ctx.getSource().getServer());
                    ctx.getSource().sendSuccess(() -> Component.literal(
                            "[ftb-solo-quests] migration done, see log (in-memory data is not reloaded; restart to apply)"), true);
                    return 1;
                }))
                .then(Commands.literal("status").executes(ctx -> {
                    Path dir = ctx.getSource().getServer().getWorldPath(ServerQuestFile.FTBQUESTS_DATA);
                    if (!Files.exists(dir)) {
                        ctx.getSource().sendSuccess(() -> Component.literal("[ftb-solo-quests] no ftbquests data dir"), true);
                        return 1;
                    }
                    List<String> pending = new ArrayList<>();
                    List<String> migrated = new ArrayList<>();
                    try (Stream<Path> stream = Files.list(dir)) {
                        stream.forEach(p -> {
                            String name = p.getFileName().toString();
                            if (name.endsWith(".migrated")) {
                                migrated.add(name);
                            } else if (name.contains("-") && name.endsWith(".snbt")) {
                                pending.add(name);
                            }
                        });
                    } catch (IOException e) {
                        ctx.getSource().sendFailure(Component.literal("[ftb-solo-quests] failed to list dir: " + e.getMessage()));
                        return 1;
                    }
                    ctx.getSource().sendSuccess(() -> Component.literal("[ftb-solo-quests] pending party saves: " + pending.size()), true);
                    pending.forEach(n -> ctx.getSource().sendSuccess(() -> Component.literal("  " + n), true));
                    ctx.getSource().sendSuccess(() -> Component.literal("[ftb-solo-quests] migrated: " + migrated.size()), true);
                    migrated.forEach(n -> ctx.getSource().sendSuccess(() -> Component.literal("  " + n), true));
                    return 1;
                })));
    }
}
