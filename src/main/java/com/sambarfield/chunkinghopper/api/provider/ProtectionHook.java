/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.api.provider;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import com.sambarfield.chunkinghopper.core.ChunkingHopper;
import com.sambarfield.chunkinghopper.core.model.Result;

/*
    Interface for protection checks
 */
public interface ProtectionHook {

    default void initialize(ChunkingHopper plugin) {
    }

    Result canAccess(Player player, Location location);

    // Collector can only link to a storage medium in the same region. In vanilla, this checks the two locations are in the same world.
    // For Skyblock, this checks if the two locations are on the same island.
    default Result isSameRegion(Location locA, Location locB) {
        return Result.allow();
    }

    /**
     * @param location The location to check
     * @return true if this hook has a specific privilege system (like an island)
     * at this specific location.
     */
    default boolean isSpecificAt(Location location) {
        return false;
    }
}
