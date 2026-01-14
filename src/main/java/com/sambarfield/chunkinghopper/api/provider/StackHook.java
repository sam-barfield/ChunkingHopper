/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.api.provider;

import org.bukkit.entity.Item;

public interface StackHook {

    int getAmount(Item item);

    void update(Item item, int amount);
}
