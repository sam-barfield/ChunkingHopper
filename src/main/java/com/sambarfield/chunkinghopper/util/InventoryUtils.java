/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.util;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class InventoryUtils {
    // Calculates how full an inventory is and returns a percentage
    public static double getInventoryFullness(Inventory inventory) {
        ItemStack[] contents = inventory.getStorageContents();
        if (contents.length == 0) return 0.0;

        double totalFullness = 0.0;
        for (ItemStack item : contents) {
            if (item == null || item.getType().isAir()) {
                continue;
            }

            // Calculate the percentage fullness of this slot
            double slotFullness = (double) item.getAmount() / item.getMaxStackSize();
            totalFullness += slotFullness;
        }

        // Average out the fullness across the total amount of slots
        double percentage = (totalFullness / contents.length) * 100.0;
        // Clamp the percentage to 0-100
        return Math.min(100.0, Math.max(0.0, percentage));
    }

    //  Returns "Full", "Empty", or a percent "10%"
    public static String getInventoryFullnessString(Inventory inventory) {
        double fullness = getInventoryFullness(inventory);

        if (fullness == 0.0) return "Empty";
        if (fullness == 100.0) return "Full";

        return String.format("%.1f%%", fullness);
    }
}
