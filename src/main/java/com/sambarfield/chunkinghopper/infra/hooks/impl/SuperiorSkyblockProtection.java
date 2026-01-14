/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.infra.hooks.impl;

import com.bgsoftware.superiorskyblock.api.SuperiorSkyblockAPI;
import com.bgsoftware.superiorskyblock.api.island.Island;
import com.bgsoftware.superiorskyblock.api.island.IslandPrivilege;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import com.sambarfield.chunkinghopper.api.provider.ProtectionHook;
import com.sambarfield.chunkinghopper.core.ChunkingHopper;
import com.sambarfield.chunkinghopper.core.model.Result;

public class SuperiorSkyblockProtection implements ProtectionHook {

    private IslandPrivilege accessPrivilege;

    @Override
    public void initialize(ChunkingHopper plugin) {
        registerPrivilege();
    }

    private void registerPrivilege() {
        String privilegeName = "chunkinghopper_access";
        if (accessPrivilege == null) {

            IslandPrivilege privilege = null;

            try {
                privilege = IslandPrivilege.getByName(privilegeName);
            } catch (NullPointerException ignored) {
            }

            if (privilege != null) {
                this.accessPrivilege = privilege;
            } else {
                IslandPrivilege.register(privilegeName);
                this.accessPrivilege = IslandPrivilege.getByName(privilegeName);
            }
        }
    }

    // Check if a player has permission to access collectors for an island
    public Result canAccess(Player player, Location location) {
        Island island = SuperiorSkyblockAPI.getIslandAt(location);
        if (island == null) return Result.allow();

        if (island.hasPermission(player, accessPrivilege)) {
            return Result.allow();
        }

        return Result.denied(Component.text("You do not have permission on this island.").color(NamedTextColor.RED));
    }

    @Override
    public Result isSameRegion(Location locA, Location locB) {
        Island islandA = SuperiorSkyblockAPI.getIslandAt(locA);
        Island islandB = SuperiorSkyblockAPI.getIslandAt(locB);

        // Even neither location is islands then no problem from Skyblock
        if (islandA == null && islandB == null)
            return Result.allow();

        // If one of them is, then they must be different regions
        if (islandA == null || islandB == null)
            return Result.denied(Component.text("Cannot link outside an island.").color(NamedTextColor.RED));

        if (islandA.equals(islandB))
            return Result.allow();

        return Result.denied(Component.text("Cannot link across islands.").color(NamedTextColor.RED));
    }

    @Override
    public boolean isSpecificAt(Location location) {
        // We only override ownership if there is actually an island here.
        // If the location is in a Vanilla world/Spawn, island will be null,
        // and we return false.
        return SuperiorSkyblockAPI.getIslandAt(location) != null;
    }

}