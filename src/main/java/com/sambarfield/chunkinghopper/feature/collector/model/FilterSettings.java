/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.feature.collector.model;

import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;

public class FilterSettings {
    private final List<ItemStack> items;
    private boolean whitelist;

    public FilterSettings(boolean whitelist, List<ItemStack> items) {
        this.whitelist = whitelist;
        this.items = items != null ? items : new ArrayList<>();
    }

    public boolean allows(ItemStack stack) {
        // If empty, either allow everything (whitelist) or deny everything (blacklist)
        if (items.isEmpty())
            return whitelist;

        boolean match = items.stream().anyMatch(filterItem -> isSimilarIgnoreDamage(filterItem, stack));
        return whitelist == match;
    }

    // Damaged tools/armour will not match a full durability filter item of the same
    // type, so this is required.
    private boolean isSimilarIgnoreDamage(ItemStack filterItem, ItemStack inputItem) {
        if (filterItem == null || inputItem == null)
            return false;

        if (filterItem.getType() != inputItem.getType())
            return false;

        // If both the filter and input don't have any meta-data, then they are likely
        // simple items like stone
        if (!filterItem.hasItemMeta() && !inputItem.hasItemMeta())
            return true;

        ItemMeta filterMeta = filterItem.getItemMeta();
        ItemMeta inputMeta = inputItem.getItemMeta();

        // If they are damageable items, we can sync the damage and then compare.
        if (filterMeta instanceof Damageable filterDmg && inputMeta instanceof Damageable inputDmg) {
            Damageable cloneFilterMeta = filterDmg.clone();
            // Make the filter item damage match the input item
            cloneFilterMeta.setDamage(inputDmg.getDamage());

            return cloneFilterMeta.equals(inputMeta);
        }

        // For anything else use the default method
        return filterItem.isSimilar(inputItem);
    }

    public boolean isWhitelist() {
        return whitelist;
    }

    public void setWhitelist(boolean whitelist) {
        this.whitelist = whitelist;
    }

    public List<ItemStack> getItems() {
        return items;
    }
}
