/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.feature.effects;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;

public class EffectService {

    public static void playCollectorPickupEffect(Location location) {
        World world = location.getWorld();

        location = location.toCenterLocation().add(0, 0.6, 0);

        if (world != null) {
            world.spawnParticle(Particle.HAPPY_VILLAGER, location, 3, 0.2, 0.1, 0.2, 0.02);
            world.playSound(location, Sound.ENTITY_ITEM_PICKUP, 0.3f, 1.5f);
        }
    }
}
