/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.infra.hooks.impl;

import org.bukkit.entity.Item;
import com.sambarfield.chunkinghopper.api.provider.StackHook;

public class VanillaStackHook implements StackHook {

    @Override
    public int getAmount(Item item) {
        return item.getItemStack().getAmount();
    }

    @Override
    public void update(Item item, int remaining) {
        if (remaining <= 0) {
            item.remove();
        } else {
            item.getItemStack().setAmount(remaining);
        }
    }
}