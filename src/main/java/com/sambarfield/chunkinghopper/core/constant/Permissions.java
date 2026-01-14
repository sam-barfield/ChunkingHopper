/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.core.constant;

import org.bukkit.entity.Player;
import org.bukkit.permissions.Permissible;
import org.bukkit.permissions.PermissionAttachmentInfo;

public enum Permissions {
    MANAGE("chunkinghopper.manage"),
    GIVE("chunkinghopper.give"),
    RELOAD("chunkinghopper.reload"),
    TELEPORT("chunkinghopper.teleport"),
    MANAGER_OTHERS("chunkinghopper.manage_others"),
    MAX_COLLECTORS("chunkinghopper.max_collectors."),
    MANAGE_TRUST("chunkinghopper.manage_trust"),
    REPAIR("chunkinghopper.repair");

    private final String node;

    Permissions(String node) {
        this.node = node;
    }

    public boolean has(Permissible permissible) {
        return permissible.hasPermission(this.node);
    }

    // Get the limit of a permission, e.g., max_collectors.<limit>
    public Integer getLimit(Player player, int defaultLimit) {
        if (player.isOp() || player.hasPermission(this.node + "unlimited")) {
            return Integer.MAX_VALUE;
        }

        int max = defaultLimit;

        for (PermissionAttachmentInfo attachment : player.getEffectivePermissions()) {
            String permission = attachment.getPermission();

            if (permission.startsWith(this.node)) {
                try {
                    String valueStr = permission.substring(this.node.length());
                    int value = Integer.parseInt(valueStr);

                    if (value > max)
                        max = value;
                } catch (NumberFormatException ignored) {
                }
            }
        }

        return max;
    }
}