/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.infra.hooks.impl;

import com.sk89q.worldedit.bukkit.BukkitAdapter;
import com.sk89q.worldguard.WorldGuard;
import com.sk89q.worldguard.bukkit.WorldGuardPlugin;
import com.sk89q.worldguard.protection.ApplicableRegionSet;
import com.sk89q.worldguard.protection.flags.Flag;
import com.sk89q.worldguard.protection.flags.StateFlag;
import com.sk89q.worldguard.protection.flags.registry.FlagConflictException;
import com.sk89q.worldguard.protection.flags.registry.FlagRegistry;
import com.sk89q.worldguard.protection.regions.RegionContainer;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import com.sambarfield.chunkinghopper.api.provider.ProtectionHook;
import com.sambarfield.chunkinghopper.core.model.Result;

public class WorldGuardProtection implements ProtectionHook {

    private static StateFlag CHUNKINGHOPPER_STATEFLAG;

    public static void registerFlag() {
        if (Bukkit.getServer().getPluginManager().getPlugin("WorldGuard") != null) {
            FlagRegistry registry = WorldGuard.getInstance().getFlagRegistry();
            try {
                StateFlag flag = new StateFlag("chunkinghopper-access", true);
                registry.register(flag);
                CHUNKINGHOPPER_STATEFLAG = flag;
            } catch (FlagConflictException e) {
                // Flag already registered
                Flag<?> existing = registry.get("chunkinghopper-access");
                if (existing instanceof StateFlag)
                    CHUNKINGHOPPER_STATEFLAG = (StateFlag) existing;
                else throw new RuntimeException("WorldGuard flag conflict: chunkinghopper-access");
            }
        }

    }

    // Check if a player has permission to access collectors in a world guard region
    public Result canAccess(Player player, Location location) {
        RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
        StateFlag.State query = container.createQuery()
                .queryState(BukkitAdapter.adapt(location), WorldGuardPlugin.inst().wrapPlayer(player), CHUNKINGHOPPER_STATEFLAG);

        if (StateFlag.State.ALLOW.equals(query))
            return Result.allow();

        return Result.denied(Component.text("You cannot use collectors here.").color(NamedTextColor.RED));
    }

    @Override
    public boolean isSpecificAt(Location location) {
        // If the location is within a worldguard region, then the region rules apply
        RegionContainer container = WorldGuard.getInstance().getPlatform().getRegionContainer();
        ApplicableRegionSet set = container.createQuery().getApplicableRegions(BukkitAdapter.adapt(location));
        return set.size() > 0;
    }

}