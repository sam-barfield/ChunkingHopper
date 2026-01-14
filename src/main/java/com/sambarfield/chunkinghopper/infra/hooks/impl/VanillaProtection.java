/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.infra.hooks.impl;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import com.sambarfield.chunkinghopper.api.provider.ProtectionHook;
import com.sambarfield.chunkinghopper.core.model.Result;

public class VanillaProtection implements ProtectionHook {

    @Override
    public Result canAccess(Player player, Location location) {
        // In vanilla, there are no claims, so you can generally access everything.
        // You could add spawn protection checks here if you wanted.
        return Result.allow();
    }

    @Override
    public Result isSameRegion(Location locA, Location locB) {
        if (locA.getWorld().equals(locB.getWorld()))
            return Result.allow();

        return Result.denied(Component.text("Cannot link across worlds.").color(NamedTextColor.RED));
    }
}
