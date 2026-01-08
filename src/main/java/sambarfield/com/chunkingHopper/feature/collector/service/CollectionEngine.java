package sambarfield.com.chunkingHopper.feature.collector.service;

import org.bukkit.Location;
import org.bukkit.block.Container;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import sambarfield.com.chunkingHopper.feature.collector.item.CollectorItem;
import sambarfield.com.chunkingHopper.feature.collector.model.ChunkKey;
import sambarfield.com.chunkingHopper.feature.collector.model.Collector;
import sambarfield.com.chunkingHopper.feature.collector.model.CollectorResult;
import sambarfield.com.chunkingHopper.feature.linking.item.LinkerItem;
import sambarfield.com.chunkingHopper.feature.visualisation.VisualisationService;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;

// TODO emit collection event and confirm not cancelled before attempt
public class CollectionEngine {

    private final CollectorIndex index;
    private final CollectorItem collectorItem;
    private final LinkerItem linkerItem;
    private final VisualisationService visualisationService;

    public CollectionEngine(CollectorIndex index, CollectorItem collectorItem,
                            LinkerItem linkerItem, VisualisationService visualisationService) {
        this.index = index;
        this.collectorItem = collectorItem;
        this.linkerItem = linkerItem;
        this.visualisationService = visualisationService;
    }

    /**
     * Attempts to collect an ItemStack into the collector's linked storage.
     * Returns the result with success status and remaining items.
     */
    public CollectorResult processItemStack(ItemStack stack, Location loc) {
        if (stack == null || stack.getType().isAir())
            return new CollectorResult(false, 0);

        // Prevent collector picking up collectors or linkers
        if (collectorItem.isInstance(stack) || linkerItem.isInstance(stack)) {
            return new CollectorResult(false, null);
        }

        ChunkKey key = ChunkKey.from(loc.getChunk());
        Set<Collector> collectors = index.getCollectorsInChunk(key);
        if (collectors.isEmpty())
            return new CollectorResult(false, null);

        // Get the true number of items in this stack to support overstacked items
        int totalToMove = stack.getAmount();
        int maxStack = stack.getType().getMaxStackSize();

        Map<Collector, Integer> contributions = null;

        for (Collector collector : collectors) {
            if (totalToMove <= 0)
                break;

            // Filter check
            if (!collector.getFilter().allows(stack))
                continue;

            // Check chest link
            Location chestLoc = collector.getLinkedChest();
            if (chestLoc == null || !chestLoc.isWorldLoaded())
                continue;
            if (!(chestLoc.getBlock().getState() instanceof Container container))
                continue;

            int amountBeforeThisCollector = totalToMove;

            // Add to target inventory
            Inventory targetInv = container.getInventory();

            // Loop because we might need to fill multiple slots
            while (totalToMove > 0) {
                int amountToOffer = Math.min(totalToMove, maxStack);
                ItemStack subStack = stack.clone();
                subStack.setAmount(amountToOffer);

                Map<Integer, ItemStack> leftovers = targetInv.addItem(subStack);

                if (leftovers.isEmpty()) {
                    // Successfully added the full substack
                    totalToMove -= amountToOffer;
                    collector.setFullOnLastPickup(false);
                } else {
                    int remainingInSubStack = leftovers.get(0).getAmount();
                    int actuallyAdded = amountToOffer - remainingInSubStack;
                    totalToMove -= actuallyAdded;

                    // If we couldn't even fit the whole substack, this chest is full
                    collector.setFullOnLastPickup(true);
                    break;
                }
            }

            // Record how much this collector took from the total
            int takenByThisCollector = amountBeforeThisCollector - totalToMove;
            if (takenByThisCollector > 0) {
                if (contributions == null)
                    contributions = new HashMap<>();
                contributions.put(collector, takenByThisCollector);
            }
        }

        if (contributions != null) {
            contributions.forEach((collector, amount) -> {
                // Record collection amount
                collector.getStats().add(amount);

                // Play collection effect
                visualisationService.playPickupEffect(collector.getLocation());
            });
        }

        // Return the collection attempt result
        return new CollectorResult(true, totalToMove);
    }
}