/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.feature.collector.listener;

import dev.rosewood.rosestacker.event.EntityStackMultipleDeathEvent;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.event.entity.ItemSpawnEvent;
import org.bukkit.inventory.ItemStack;
import com.sambarfield.chunkinghopper.core.ChunkingHopper;
import com.sambarfield.chunkinghopper.feature.collector.model.CollectorResult;
import com.sambarfield.chunkinghopper.feature.collector.service.CollectorService;
import com.sambarfield.chunkinghopper.infra.hooks.HookManager;

import java.util.Iterator;
import java.util.List;

public class ItemSpawnListener implements Listener {
    private final CollectorService collectorService;
    private final HookManager hookManager;
    private final ChunkingHopper plugin;

    public ItemSpawnListener(CollectorService collectorService, HookManager hookManager, ChunkingHopper plugin) {
        this.collectorService = collectorService;
        this.hookManager = hookManager;
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onItemSpawn(ItemSpawnEvent event) {
        Item item = event.getEntity();

        int totalAmount = hookManager.getStackHook().getAmount(item);
        ItemStack toProcess = item.getItemStack().clone();
        toProcess.setAmount(totalAmount);

        CollectorResult result = collectorService.processItemStack(toProcess, item.getLocation());

        // Do nothing if the collector failed
        if (!result.success()) {
            return;
        }

        // Prevent item spawning if fully collected
        if (result.remaining() <= 0) {
            event.setCancelled(true);
        }

        // If it's a partial collection or full, update/remove using a stack hook
        hookManager.getStackHook().update(item, result.remaining());
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onMobDeath(EntityDeathEvent event) {
        if (event.getDrops().isEmpty()) {
            return;
        }

        Location deathLoc = event.getEntity().getLocation();
        Iterator<ItemStack> it = event.getDrops().iterator();

        while (it.hasNext()) {
            ItemStack stack = it.next();

            CollectorResult result = collectorService.processItemStack(stack, deathLoc);

            // Do nothing if the collector failed
            if (!result.success()) {
                continue;
            }

            // Remove from ground drops
            if (result.remaining() <= 0) {
                it.remove();
                // Move to the next item
                continue;
            }

            // Partial collection, so update stack size
            stack.setAmount(result.remaining());
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onStackedMobDeath(EntityStackMultipleDeathEvent event) {
        /*
            RoseStacker calls this event off the main thread, and the collection engine must run on the
            main thread. Executing the code in a bukkit task will ensure it is run back on the main thread.
         */
        List<ItemStack> drops = event.calculateFinalEntityDrops().getDrops().stream()
                .map(ItemStack::clone)
                .toList();

        Location deathLoc = event.getStack().getLocation();
        int xpDrop = event.calculateFinalEntityDrops().getExperience();
        event.getEntityDrops().clear();

        Bukkit.getScheduler().runTask(plugin, () -> {
            // Drop experience normally
            if (xpDrop > 0) {
                deathLoc.getWorld().spawn(deathLoc, ExperienceOrb.class, orb -> {
                    orb.setExperience(xpDrop);
                });
            }

            for (ItemStack stack : drops) {
                CollectorResult result = collectorService.processItemStack(stack, deathLoc);

                // Instead of doing nothing on fail, drop the item naturally as the entity drops were cleared
                if (!result.success()) {
                    deathLoc.getWorld().dropItemNaturally(deathLoc, stack);
                } else if (result.remaining() > 0) {
                    // If there are still items remaining, they need to be dropped as well
                    stack.setAmount(result.remaining());
                    deathLoc.getWorld().dropItemNaturally(deathLoc, stack);
                }
            }
        });
    }
}
