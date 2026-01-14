/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.feature.collector.service;

import org.bukkit.Location;
import org.bukkit.block.Block;
import org.bukkit.block.Container;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import com.sambarfield.chunkinghopper.api.event.PostCollectEvent;
import com.sambarfield.chunkinghopper.api.event.PreCollectEvent;
import com.sambarfield.chunkinghopper.feature.collector.item.CollectorItem;
import com.sambarfield.chunkinghopper.feature.collector.model.ChunkKey;
import com.sambarfield.chunkinghopper.feature.collector.model.Collector;
import com.sambarfield.chunkinghopper.feature.collector.model.CollectorResult;
import com.sambarfield.chunkinghopper.feature.linking.item.LinkerItem;

import java.util.Map;
import java.util.Set;

public class CollectionEngine {

    private final CollectorIndex index;
    private final CollectorItem collectorItem;
    private final LinkerItem linkerItem;

    public CollectionEngine(CollectorIndex index, CollectorItem collectorItem,
                            LinkerItem linkerItem) {
        this.index = index;
        this.collectorItem = collectorItem;
        this.linkerItem = linkerItem;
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

        for (Collector collector : collectors) {
            if (totalToMove <= 0)
                break;

            // Don't collect if redstone sensitive
            if (collector.isRedstoneSensitive()) {
                Block block = collector.getLocation().getBlock();
                if (block.isBlockPowered() || block.isBlockIndirectlyPowered())
                    continue;
            }

            // Filter check
            if (!collector.getFilter().allows(stack))
                continue;

            // Check chest link
            Location chestLoc = collector.getLinkedChest();
            if (chestLoc == null || !chestLoc.isWorldLoaded())
                continue;

            // If the storage link is not a container, then it's been deleted/replaced
            if (!(chestLoc.getBlock().getState() instanceof Container container)) {
                collector.setLinkedChest(null);
                continue;
            }

            PreCollectEvent event = new PreCollectEvent(collector, stack, loc, totalToMove);
            event.callEvent();

            if (event.isCancelled())
                continue;

            totalToMove = Math.min(totalToMove, event.getAmountToCollect());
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
                // Inform listeners this collector collected items
                PostCollectEvent postCollectEvent = new PostCollectEvent(collector, stack, takenByThisCollector);
                postCollectEvent.callEvent();
            }
        }

        // Return the collection attempt result
        return new CollectorResult(true, totalToMove);
    }
}