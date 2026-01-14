/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.feature.effects.type;

import org.bukkit.entity.Player;

public interface Visualisation {
    void render(Player player);

    Object getSource();

    String getType();
}
