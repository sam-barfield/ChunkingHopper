/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.infra.hooks.impl;

import dev.rosewood.rosestacker.api.RoseStackerAPI;
import dev.rosewood.rosestacker.stack.StackedItem;
import org.bukkit.entity.Item;
import com.sambarfield.chunkinghopper.api.provider.StackHook;

public class RoseStackerHook implements StackHook {

    @Override
    public int getAmount(Item item) {
        if (RoseStackerAPI.getInstance().isItemStacked(item)) {
            StackedItem stacked = RoseStackerAPI.getInstance().getStackedItem(item);
            return stacked != null ? stacked.getStackSize() : item.getItemStack().getAmount();
        }
        return item.getItemStack().getAmount();
    }

    @Override
    public void update(Item item, int remaining) {
        if (remaining <= 0) {
            item.remove();
            return;
        }

        if (RoseStackerAPI.getInstance().isItemStacked(item)) {
            StackedItem stacked = RoseStackerAPI.getInstance().getStackedItem(item);
            if (stacked != null) {
                stacked.setStackSize(remaining);
                return;
            }
        }

        item.getItemStack().setAmount(remaining);
    }
}