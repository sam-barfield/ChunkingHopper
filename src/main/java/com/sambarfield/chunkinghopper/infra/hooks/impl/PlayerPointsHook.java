/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.infra.hooks.impl;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.black_ixx.playerpoints.PlayerPoints;
import org.bukkit.entity.Player;
import com.sambarfield.chunkinghopper.api.provider.EconomyHook;
import com.sambarfield.chunkinghopper.core.model.Result;

public class PlayerPointsHook implements EconomyHook {

    @Override
    public Result take(Player player, int amount) {
        boolean success = PlayerPoints.getInstance().getAPI().take(player.getUniqueId(), amount);
        if (success) return Result.allow();
        else {
            return Result.denied(Component.text("Not enough credits.").color(NamedTextColor.RED));
        }
    }
}
