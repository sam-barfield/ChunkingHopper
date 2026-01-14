/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.feature.collector.task;

import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import com.sambarfield.chunkinghopper.feature.collector.model.ChunkKey;
import com.sambarfield.chunkinghopper.feature.collector.model.CollectorResult;
import com.sambarfield.chunkinghopper.feature.collector.service.CollectorService;
import com.sambarfield.chunkinghopper.infra.config.ConfigurationService;
import com.sambarfield.chunkinghopper.infra.hooks.HookManager;

public class ItemScannerTask extends BukkitRunnable {
    private final CollectorService collectorService;
    private final HookManager hookManager;
    private final ConfigurationService configService;

    public ItemScannerTask(CollectorService collectorService, HookManager hookManager,
                           ConfigurationService configService) {
        this.collectorService = collectorService;
        this.hookManager = hookManager;
        this.configService = configService;
    }

    @Override
    public void run() {
        /*
            Loops through the chunk index, rather than through worlds. This avoids
            scanning items in the worlds or chunks that have no collectors.
         */
        for (ChunkKey chunkKey : collectorService.getIndex().getCollectingChunks()) {
            // Validate the world exists and the chunk is loaded
            World world = Bukkit.getWorld(chunkKey.world());
            if (world == null) continue;

            boolean chunkLoaded = world.isChunkLoaded(chunkKey.x(), chunkKey.z());
            if (!chunkLoaded) continue;

            Chunk chunk = world.getChunkAt(chunkKey.x(), chunkKey.z());

            // Loop through each item in this chunk, since we know there is a collector here
            for (Entity entity : chunk.getEntities()) {
                if (!(entity instanceof Item item)) continue;

                if (!item.isValid() || item.isDead()) continue;

                // We need to check the age of the item is longer than a second,
                // otherwise the scanner will fight with the item spawn listener.
                if (item.getTicksLived() < configService.getConfig().collector().scanner().itemAgeDelayTicks())
                    continue;

                int totalAmount = hookManager.getStackHook().getAmount(item);
                ItemStack toProcess = item.getItemStack().clone();
                toProcess.setAmount(totalAmount);

                CollectorResult result = collectorService.processItemStack(toProcess, item.getLocation());

                // Do nothing if the collector failed
                if (!result.success())
                    continue;

                // Let the provider handle what to do with the remaining amount
                hookManager.getStackHook().update(item, result.remaining());
            }
        }
    }
}
