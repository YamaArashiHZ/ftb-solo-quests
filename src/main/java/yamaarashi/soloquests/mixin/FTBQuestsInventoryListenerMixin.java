package yamaarashi.soloquests.mixin;

import dev.architectury.hooks.level.entity.PlayerHooks;
import dev.ftb.mods.ftbquests.quest.ServerQuestFile;
import dev.ftb.mods.ftbquests.quest.task.Task;
import dev.ftb.mods.ftbquests.quest.TeamData;
import dev.ftb.mods.ftbquests.util.FTBQuestsInventoryListener;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mixin(value = FTBQuestsInventoryListener.class, remap = false)
public abstract class FTBQuestsInventoryListenerMixin {

    @Shadow(remap = false)
    private static Map<Item, List<ItemStack>> inventorySummaryCache;
    @Shadow(remap = false)
    private static List<ItemStack> nonEmptyStacks;
    @Shadow(remap = false)
    private static void buildInventorySummary(ServerPlayer player) { }

    @Overwrite(remap = false)
    public static void detect(ServerPlayer player, ItemStack craftedItem, long sourceTask) {
        ServerQuestFile file = ServerQuestFile.INSTANCE;

        if (file == null || PlayerHooks.isFake(player)) {
            return;
        }

        List<Task> tasksToCheck = craftedItem.isEmpty() ? file.getSubmitTasks() : file.getCraftingTasks();

        if (!tasksToCheck.isEmpty()) {
            TeamData data = file.getOrCreateTeamData(player);   // ← 修复点：按玩家 UUID 取档（原来按队伍）

            if (data != null && !data.isLocked()) {
                file.withPlayerContext(player, () -> {
                    buildInventorySummary(player);
                    for (Task task : tasksToCheck) {
                        if (task.id != sourceTask && data.canStartTasks(task.getQuest())) {
                            task.submitTask(data, player, craftedItem);
                        }
                    }
                    inventorySummaryCache.clear();
                    nonEmptyStacks.clear();
                });
            }
        }
    }
}