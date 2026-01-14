/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.infra.hooks.impl;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import com.sambarfield.chunkinghopper.api.provider.ProtectionHook;
import com.sambarfield.chunkinghopper.core.ChunkingHopper;
import com.sambarfield.chunkinghopper.core.model.Result;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CompositeProtectionHook implements ProtectionHook {

    private final List<ProtectionHook> hooks = new ArrayList<>();

    @Override
    public void initialize(ChunkingHopper plugin) {
        // Initialise all protection hooks
        for (ProtectionHook hook : hooks) {
            hook.initialize(plugin);
        }
    }

    public void addHook(ProtectionHook hook) {
        this.hooks.add(hook);
    }

    public List<ProtectionHook> getHooks() {
        return Collections.unmodifiableList(hooks);
    }

    public boolean isEmpty() {
        return hooks.isEmpty();
    }

    @Override
    public Result canAccess(Player player, Location location) {
        for (ProtectionHook hook : hooks) {
            Result result = hook.canAccess(player, location);
            if (!result.allowed()) {
                return result;
            }
        }

        return Result.allow();
    }

    @Override
    public Result isSameRegion(Location locA, Location locB) {
        for (ProtectionHook hook : hooks) {
            Result result = hook.isSameRegion(locA, locB);
            if (!result.allowed()) {
                return result;
            }
        }

        return Result.allow();
    }

    @Override
    public boolean isSpecificAt(Location location) {
        for (ProtectionHook hook : hooks) {
            if (hook.isSpecificAt(location)) {
                return true;
            }
        }
        return false;
    }
}