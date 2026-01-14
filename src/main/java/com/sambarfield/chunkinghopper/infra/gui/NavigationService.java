/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.infra.gui;

import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.Stack;
import java.util.UUID;

// Track navigation between menus for a player
public class NavigationService {
    private final Map<UUID, Stack<Runnable>> history = new HashMap<>();

    public void navigateTo(Player viewer, Runnable openAction, boolean isBackAction) {
        if (!isBackAction) {
            history.computeIfAbsent(viewer.getUniqueId(), k -> new Stack<>()).push(openAction);
        }
        openAction.run();
    }

    public void goBack(Player viewer) {
        Stack<Runnable> stack = history.get(viewer.getUniqueId());
        if (stack != null && stack.size() > 1) {
            stack.pop(); // Remove current
            Runnable previous = stack.peek();
            navigateTo(viewer, previous, true);
        } else {
            clearHistory(viewer);
            viewer.closeInventory();
        }
    }

    public void clearHistory(Player viewer) {
        history.remove(viewer.getUniqueId());
    }
}
