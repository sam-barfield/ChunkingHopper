package sambarfield.com.chunkingHopper.service.collector;

import org.bukkit.Location;
import org.bukkit.block.Container;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import sambarfield.com.chunkingHopper.ChunkingHopper;
import sambarfield.com.chunkingHopper.model.ChunkKey;
import sambarfield.com.chunkingHopper.model.Collector;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class CollectionEngine {
    private final ChunkingHopper plugin;
    private final SpatialIndex index;

    public CollectionEngine(ChunkingHopper plugin, SpatialIndex index) {
        this.plugin = plugin;
        this.index = index;
    }

    // Attempts to collect an ItemStack into the collector's linked storage.
    // Returns the remaining number of items in the stack, or 0 if fully collected.
    public CollectorResult processItemStack(ItemStack stack, Location loc) {
        if (stack == null || stack.getType().isAir()) return new CollectorResult(false, 0);

        // Prevent collector picking up collectors or linkers
        if (plugin.getItemManager().getCollectorItem().isInstance(stack) || plugin.getItemManager().getLinkerItem().isInstance(stack)) {
            return new CollectorResult(false, null);
        }

        ChunkKey key = ChunkKey.from(loc.getChunk());
        Set<Collector> collectors = index.getCollectorsInChunk(key);
        if (collectors.isEmpty()) return new CollectorResult(false, null);

        // Get the true number of items in this stack to support overstacked items.
        int totalToMove = stack.getAmount();
        int initialAmount = totalToMove;
        int maxStack = stack.getType().getMaxStackSize();

        List<Collector> collectedBy = null;

        for (Collector collector : collectors) {
            if (totalToMove <= 0) break;
            // Filter check
            if (!collector.getFilter().allows(stack)) continue;

            // Check chest link
            Location chestLoc = collector.getLinkedChest();
            if (chestLoc == null || !chestLoc.isWorldLoaded()) continue;
            if (!(chestLoc.getBlock().getState() instanceof Container container)) continue;

            if (collectedBy == null) collectedBy = new ArrayList<>();
            collectedBy.add(collector);

            // Add to target inv
            Inventory targetInv = container.getInventory();
            // We loop because we might need to fill multiple slots
            while (totalToMove > 0) {
                int amountToOffer = Math.min(totalToMove, maxStack);
                ItemStack subStack = stack.clone();
                subStack.setAmount(amountToOffer);

                Map<Integer, ItemStack> leftovers = targetInv.addItem(subStack);

                if (leftovers.isEmpty()) {
                    // Successfully added the full sub-stack
                    totalToMove -= amountToOffer;
                } else {
                    int remainingInSubStack = leftovers.get(0).getAmount();
                    int actuallyAdded = amountToOffer - remainingInSubStack;
                    totalToMove -= actuallyAdded;

                    // If we couldn't even fit the whole substack, this chest is full.
                    break;
                }
            }
        }

        // 3. Update the original stack amount
        stack.setAmount(totalToMove);

        // Play collection effect
        if (totalToMove < initialAmount) {
            for (Collector collector : collectedBy) {
                plugin.getItemManager().getCollectorItem().playCollectionEffect(collector);
            }
        }

        // Return the collection attempt result
        return new CollectorResult(true, totalToMove);
    }
}
