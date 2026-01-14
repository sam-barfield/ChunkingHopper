/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.feature.collector.item;

import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Material;
import org.bukkit.Nameable;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.TileState;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import com.sambarfield.chunkinghopper.core.ChunkingHopper;
import com.sambarfield.chunkinghopper.feature.collector.model.Collector;
import com.sambarfield.chunkinghopper.infra.config.ConfigurationService;

import java.util.UUID;

public class CollectorItem {
    private final NamespacedKey collectorKey;
    private final NamespacedKey levelKey;
    private final NamespacedKey collectorIdKey;
    private final ConfigurationService configService;

    public CollectorItem(ChunkingHopper plugin, ConfigurationService configService) {
        this.configService = configService;
        this.collectorKey = new NamespacedKey(plugin, "is_collector");
        this.levelKey = new NamespacedKey(plugin, "collector_level");
        this.collectorIdKey = new NamespacedKey(plugin, "collector_uuid");
    }

    public ItemStack create(Integer level) {
        ItemStack item = new ItemStack(Material.HOPPER);
        ItemMeta meta = item.getItemMeta();

        meta.displayName(configService.parse(configService.getMessages().collector().itemName(),
                Placeholder.unparsed("level", level.toString())));
        meta.getPersistentDataContainer().set(collectorKey, PersistentDataType.BYTE, (byte) 1);
        meta.getPersistentDataContainer().set(levelKey, PersistentDataType.INTEGER, level);

        item.setItemMeta(meta);
        return item;
    }

    public boolean isInstance(ItemStack item) {
        return item != null && item.hasItemMeta() &&
                item.getItemMeta().getPersistentDataContainer().has(collectorKey, PersistentDataType.BYTE);
    }

    public int getLevel(ItemStack item) {
        if (!isInstance(item)) return 1;
        return item.getItemMeta().getPersistentDataContainer()
                .getOrDefault(levelKey, PersistentDataType.INTEGER, 1);
    }

    public int getLevel(Block block) {
        if (block.getState() instanceof TileState state) {
            return state.getPersistentDataContainer().getOrDefault(levelKey, PersistentDataType.INTEGER, 1);
        } else {
            return 1;
        }
    }

    public UUID getCollectorUuidFromState(TileState state) {
        String id = state.getPersistentDataContainer().get(collectorIdKey, PersistentDataType.STRING);

        if (id == null) return null;
        return UUID.fromString(id);
    }

    public void updateStateWithUuid(TileState state, Collector collector) {
        state.getPersistentDataContainer().set(collectorIdKey,
                PersistentDataType.STRING, collector.getId().toString());
        state.update();
    }

    public void updateStateWithLevel(Collector collector, int level) {
        Block block = collector.getLocation().getBlock();

        if (block.getState() instanceof TileState state) {
            state.getPersistentDataContainer().set(levelKey, PersistentDataType.INTEGER, level);
            if (state instanceof Nameable nameable) {
                nameable.customName(configService.parse(configService.getMessages().collector().itemName(),
                        Placeholder.unparsed("level", collector.getLevel().toString())));
            }
            state.update();
        }
    }
}
