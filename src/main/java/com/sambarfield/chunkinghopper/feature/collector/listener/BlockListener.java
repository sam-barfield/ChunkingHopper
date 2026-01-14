/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.feature.collector.listener;

import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.TileState;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockExplodeEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityExplodeEvent;
import org.bukkit.inventory.ItemStack;
import com.sambarfield.chunkinghopper.core.constant.Permissions;
import com.sambarfield.chunkinghopper.core.model.Result;
import com.sambarfield.chunkinghopper.feature.collector.item.CollectorItem;
import com.sambarfield.chunkinghopper.feature.collector.model.ChunkKey;
import com.sambarfield.chunkinghopper.feature.collector.model.Collector;
import com.sambarfield.chunkinghopper.feature.collector.service.CollectorService;
import com.sambarfield.chunkinghopper.infra.config.ConfigurationService;

import java.util.Iterator;
import java.util.List;
import java.util.UUID;

public class BlockListener implements Listener {

    private final CollectorService collectorService;
    private final ConfigurationService configService;
    private final CollectorItem collectorItemFactory;

    public BlockListener(CollectorService collectorService, ConfigurationService configService,
                         CollectorItem collectorItemFactory) {
        this.collectorService = collectorService;
        this.configService = configService;
        this.collectorItemFactory = collectorItemFactory;
    }

    // It shouldn't be necessary to check permissions here, since the event would've been cancelled.
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlace(BlockPlaceEvent event) {
        ItemStack itemUsed = event.getItemInHand();
        if (!collectorItemFactory.isInstance(itemUsed))
            return;

        // Check if anymore collectors can be placed in that chunk
        int collectors = collectorService.getIndex().getCollectorsInChunk(ChunkKey.from(event.getBlockPlaced().getChunk())).size();
        if (collectors >= configService.getConfig().collector().limits().maxCollectorsPerChunk()) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(configService.getMessages().collector().limit().maxCollectorsChunk());
            return;
        }

        // Check if the player has exceeded their collector limit
        int playerCollectors = collectorService.getIndex().getByPlayer(event.getPlayer().getUniqueId()).size();
        int defaultLimit = configService.getConfig().collector().limits().defaultCollectorsLimit();
        int permissableLimit = Permissions.MAX_COLLECTORS.getLimit(event.getPlayer(), defaultLimit);

        if (playerCollectors >= permissableLimit) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(configService.getMessages().collector().limit().maxCollectorsPlayer());
            return;
        }

        // Place collector
        UUID id = UUID.randomUUID();
        Collector collector = new Collector(id, event.getPlayer().getUniqueId(), event.getBlockPlaced().getLocation());
        int level = collectorItemFactory.getLevel(itemUsed);
        collector.setLevel(level);

        collectorService.registerCollector(collector);

        // Update PDC State of placed hopper with collector id
        if (event.getBlock().getState() instanceof TileState state) {
            collectorItemFactory.updateStateWithUuid(state, collector);
        }
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBreak(BlockBreakEvent event) {
        if (!(event.getBlock().getState() instanceof TileState state))
            return;

        UUID id = collectorItemFactory.getCollectorUuidFromState(state);
        if (id == null)
            return;

        Collector collector = collectorService.getIndex().getById(id);
        if (collector == null) {
            event.getPlayer().sendMessage(configService.getMessages().collector().dataMissing());
            return;
        }

        // Verify the player can break this collector
        Result result = collectorService.canAccess(event.getPlayer(), collector);
        if (!result.allowed()) {
            event.setCancelled(true);
            event.getPlayer().sendMessage(result.reason());
            return;
        }

        int currentLevel = collector.getLevel();

        // Remove from index and database
        collectorService.deleteCollector(collector);

        // Drop a collector, not vanilla hopper
        event.setDropItems(false);
        event.getBlock().getWorld().dropItemNaturally(event.getBlock().getLocation(), collectorItemFactory.create(currentLevel));
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onEntityExplode(EntityExplodeEvent event) {
        handleExplosion(event.blockList());
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onBlockExplode(BlockExplodeEvent event) {
        handleExplosion(event.blockList());
    }

    private void handleExplosion(List<Block> blocks) {
        Iterator<Block> it = blocks.iterator();

        while (it.hasNext()) {
            Block block = it.next();

            if (!(block.getState() instanceof TileState state))
                continue;

            UUID id = collectorItemFactory.getCollectorUuidFromState(state);
            if (id == null)
                continue;

            Collector collector = collectorService.getIndex().getById(id);
            if (collector == null)
                continue;

            if (configService.getConfig().collector().breakOnExplosion()) {
                // If break on explosions is enabled, drop the collector naturally
                ItemStack item = collectorItemFactory.create(collector.getLevel());
                block.getWorld().dropItemNaturally(block.getLocation(), item);

                collectorService.deleteCollector(collector);
                block.setType(Material.AIR);
                it.remove();

            } else {
                // Otherwise leave the collector be
                it.remove();
            }
        }
    }
}
