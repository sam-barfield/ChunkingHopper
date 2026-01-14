package com.sambarfield.chunkinghopper.infra.hooks.impl;

import dev.rosewood.rosestacker.api.RoseStackerAPI;
import dev.rosewood.rosestacker.stack.StackedItem;
import org.bukkit.entity.Item;
import com.sambarfield.chunkinghopper.api.provider.StackHook;

public class RoseStackerHook implements StackHook {

    @Override
    public int getAmount(Item item) {
        if (RoseStackerAPI.getInstance().isItemStacked(item)) {
            StackedItem stacked = RoseStackerAPI.getInstance().getStackedItem(item);
            return stacked != null ? stacked.getStackSize() : item.getItemStack().getAmount();
        }
        return item.getItemStack().getAmount();
    }

    @Override
    public void update(Item item, int remaining) {
        if (remaining <= 0) {
            item.remove();
            return;
        }

        if (RoseStackerAPI.getInstance().isItemStacked(item)) {
            StackedItem stacked = RoseStackerAPI.getInstance().getStackedItem(item);
            if (stacked != null) {
                stacked.setStackSize(remaining);
                return;
            }
        }

        item.getItemStack().setAmount(remaining);
    }
}