package yamaarashi.soloquests.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import yamaarashi.soloquests.migration.MigrationManager;

@Mod.EventBusSubscriber(modid = "ftb_solo_quests")
public class SoloQuestsCommands {

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        CommandDispatcher<CommandSourceStack> dispatcher = event.getDispatcher();
        dispatcher.register(Commands.literal("soloquests")
                .requires(src -> src.hasPermission(2))
                .then(Commands.literal("migrate").executes(ctx -> {
                    MigrationManager.runMigration(ctx.getSource().getServer());
                    ctx.getSource().sendSuccess(() -> Component.translatable("ftb_solo_quests.command.migrate.done"), true);
                    return 1;
                }))
                .then(Commands.literal("status").executes(ctx -> {
                    MigrationManager.MigrationStatus status = MigrationManager.getMigrationStatus(ctx.getSource().getServer());
                    if (!status.dirExists()) {
                        ctx.getSource().sendSuccess(() -> Component.translatable("ftb_solo_quests.command.status.no_data"), true);
                        return 1;
                    }
                    if (status.error() != null) {
                        ctx.getSource().sendFailure(Component.translatable("ftb_solo_quests.command.status.list_failed", status.error()));
                        return 1;
                    }
                    ctx.getSource().sendSuccess(() -> Component.translatable("ftb_solo_quests.command.status.pending_count", status.pending().size()), true);
                    status.pending().forEach(n -> ctx.getSource().sendSuccess(() -> Component.literal("  " + n), true));
                    ctx.getSource().sendSuccess(() -> Component.translatable("ftb_solo_quests.command.status.migrated_count", status.migrated().size()), true);
                    status.migrated().forEach(n -> ctx.getSource().sendSuccess(() -> Component.literal("  " + n), true));
                    return 1;
                })));
    }
}
