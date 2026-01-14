/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.feature.collector.service;

import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.*;
import org.bukkit.block.BlockState;
import org.bukkit.block.TileState;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.PluginManager;
import org.bukkit.scheduler.BukkitTask;
import com.sambarfield.chunkinghopper.core.ChunkingHopper;
import com.sambarfield.chunkinghopper.core.constant.Permissions;
import com.sambarfield.chunkinghopper.core.model.Result;
import com.sambarfield.chunkinghopper.feature.collector.gui.CollectorMenuContext;
import com.sambarfield.chunkinghopper.feature.collector.item.CollectorItem;
import com.sambarfield.chunkinghopper.feature.collector.listener.BlockListener;
import com.sambarfield.chunkinghopper.feature.collector.listener.ItemCollectedListener;
import com.sambarfield.chunkinghopper.feature.collector.listener.ItemSpawnListener;
import com.sambarfield.chunkinghopper.feature.collector.listener.WorldLoadListener;
import com.sambarfield.chunkinghopper.feature.collector.model.ChunkKey;
import com.sambarfield.chunkinghopper.feature.collector.model.Collector;
import com.sambarfield.chunkinghopper.feature.collector.model.CollectorResult;
import com.sambarfield.chunkinghopper.feature.collector.persistence.CollectorRepository;
import com.sambarfield.chunkinghopper.feature.collector.task.ItemScannerTask;
import com.sambarfield.chunkinghopper.feature.trust.TrustService;
import com.sambarfield.chunkinghopper.infra.config.ConfigurationService;
import com.sambarfield.chunkinghopper.infra.hooks.HookManager;

import java.util.*;
import java.util.stream.Collectors;

public class CollectorService {

    private final ConfigurationService configService;
    private final CollectorRepository repository;
    private final HookManager hookManager;
    private final CollectorIndex index;
    private final CollectionEngine collectionEngine;
    private final ChunkingHopper plugin;
    private final CollectorItem collectorItem;
    private final TrustService trustService;

    private BukkitTask activeTask;

    public CollectorService(ConfigurationService configService, CollectorRepository repository, HookManager hookManager,
                            CollectorIndex index, CollectionEngine collectionEngine, ChunkingHopper plugin, CollectorItem collectorItem,
                            TrustService trustService) {
        this.configService = configService;
        this.repository = repository;
        this.hookManager = hookManager;
        this.collectionEngine = collectionEngine;
        this.plugin = plugin;
        this.index = index;
        this.collectorItem = collectorItem;
        this.trustService = trustService;

        // Register listeners
        PluginManager pm = plugin.getServer().getPluginManager();
        pm.registerEvents(new BlockListener(this, configService, collectorItem), plugin);
        pm.registerEvents(new ItemSpawnListener(this, hookManager, plugin), plugin);
        pm.registerEvents(new WorldLoadListener(this), plugin);
        pm.registerEvents(new ItemCollectedListener(), plugin);
    }

    public void startTask() {
        stopTask();

        long interval = configService.getConfig().collector().scanner().intervalTicks();
        long startDelayTicks = 100L;

        this.activeTask = new ItemScannerTask(this, hookManager, configService).runTaskTimer(plugin, startDelayTicks, interval);
        plugin.getLogger().info("Started Item Scanner Task [" + interval + " ticks]");
    }

    public void stopTask() {
        if (activeTask != null) {
            activeTask.cancel();
            activeTask = null;
            plugin.getLogger().info("Item Scanner Task stopped.");
        }
    }

    public Result canAccess(Player player, Collector collector) {
        // If the player is an admin - allow access
        if (Permissions.MANAGER_OTHERS.has(player)) {
            return Result.allow();
        }

        // Don't allow if a protection hook denies access
        Result protection = hookManager.getProtectionHook().canAccess(player, collector.getLocation());
        if (!protection.allowed()) {
            return protection;
        }

        // If the player is the owner or trusted, allow access
        if (trustService.isTrusted(collector.getOwner(), player.getUniqueId())) {
            return Result.allow();
        }

        // If the protection hook is specific (handles object level privileges like access rather than build/destroy),
        // then we can assume permission is granted.
        if (hookManager.getProtectionHook().isSpecificAt(collector.getLocation())) {
            return Result.allow();
        }

        return Result.denied(configService.getMessages().collector().invalidOwner());
    }

    public CollectorIndex getIndex() {
        return index;
    }

    public void updateCollector(Collector collector) {
        index.updateCollector(collector);
        repository.save(collector);
    }

    public void registerCollector(Collector collector) {
        index.register(collector);
        repository.save(collector);
    }

    public void deleteCollector(Collector collector) {
        index.unregister(collector);
        repository.delete(collector.getId());
    }

    public void loadInitialWorlds() {
        for (World world : Bukkit.getWorlds()) {
            repository.loadForWorld(world).forEach(index::register);
        }
    }

    public void loadWorld(World world) {
        repository.loadForWorld(world).forEach(index::register);
    }

    public CollectorResult processItemStack(ItemStack stack, Location loc) {
        return collectionEngine.processItemStack(stack, loc);
    }

    public boolean handleUpgrade(CollectorMenuContext ctx, boolean isMax, int cost) {
        if (isMax) return false;

        if (hookManager.getEconomyHook() == null) {
            ctx.viewer().sendMessage(configService.getMessages().collector().upgrade().unavailable());
            return false;
        }

        if (!configService.getConfig().collector().upgrades().allowUpgrades()) {
            ctx.viewer().sendMessage(configService.getMessages().collector().upgrade().unavailableConfig());
            return false;
        }

        Result result = hookManager.getEconomyHook().take(ctx.viewer(), cost);
        if (!result.allowed()) {
            ctx.viewer().sendMessage(result.reason());
            return false;
        }

        // Upgrade in memory and in the world
        ctx.collector().setLevel(2);
        collectorItem.updateStateWithLevel(ctx.collector(), 2);
        updateCollector(ctx.collector());

        ctx.viewer().sendMessage(configService.parse(configService.getMessages().collector().upgrade().success(), Placeholder.unparsed("range", "3x3 Chunks")));
        return true;
    }

    public void addToFilter(Collector collector, ItemStack item) {
        collector.getFilter().getItems().add(item);
        updateCollector(collector);
    }

    public void removeFromFilter(Collector collector, ItemStack item) {
        collector.getFilter().getItems().remove(item);
        updateCollector(collector);
    }

    public String repairChunk(Chunk chunk) {
        ChunkKey chunkKey = ChunkKey.from(chunk);

        Map<UUID, Location> chunkCollectors = Arrays.stream(chunk.getTileEntities())
                .filter(state -> state instanceof TileState tileState &&
                        collectorItem.getCollectorUuidFromState(tileState) != null)
                .collect(Collectors.toMap(
                        state -> collectorItem.getCollectorUuidFromState((TileState) state),
                        BlockState::getLocation,
                        (existing, replacement) -> existing
                ));

        Set<Collector> memCollectors = index.getCollectorsInChunk(chunkKey);
        Set<UUID> memCollectorsIds = memCollectors.stream().map(Collector::getId).collect(Collectors.toSet());

        // Check which collectors are missing from the index but exist in the chunk
        List<UUID> missingFromIndex = chunkCollectors.keySet().stream()
                .filter(id -> !memCollectorsIds.contains(id))
                .toList();

        // Check which collectors are missing from the chunk but exist in the index
        List<UUID> missingFromWorld = memCollectorsIds.stream()
                .filter(id -> !chunkCollectors.containsKey(id))
                .toList();

        if (missingFromIndex.isEmpty() && missingFromWorld.isEmpty()) return "Chunk is healthy.";

        // If they are missing from the index, they should be deleted from the chunk
        if (!missingFromIndex.isEmpty()) {
            for (UUID collectorId : missingFromIndex) {
                Location location = chunkCollectors.get(collectorId);
                location.getBlock().setType(Material.AIR);
                location.getWorld().dropItemNaturally(location,
                        collectorItem.create(collectorItem.getLevel(location.getBlock())));
            }
        }

        // If they are missing from the world, they should be removed from the index and database
        if (!missingFromWorld.isEmpty()) {
            memCollectors.stream()
                    .filter(collector -> missingFromWorld.contains(collector.getId()))
                    .forEach(this::deleteCollector);
        }

        return String.format("Chunk repaired. %d removed from memory, %d removed from world.", missingFromWorld.size(), missingFromIndex.size());
    }
}