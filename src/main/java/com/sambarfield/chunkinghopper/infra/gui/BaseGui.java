/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.infra.gui;

import dev.triumphteam.gui.guis.Gui;
import dev.triumphteam.gui.guis.GuiItem;

import java.util.List;

public class BaseGui {
    protected List<GuiItem> addItemEveryOtherSlot(Gui gui, int row, int rowSize, List<GuiItem> items) {
        for (int i = 1; i <= rowSize; i++) {
            if (items.isEmpty()) break;

            if (i % 2 == 0) {
                gui.setItem(row, i, items.getFirst());
                items.removeFirst();
            }
        }

        // Return any leftover items
        return items;
    }
}
