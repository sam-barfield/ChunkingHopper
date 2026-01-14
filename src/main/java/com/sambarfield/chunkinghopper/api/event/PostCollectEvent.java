/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.api.event;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.NonNull;
import com.sambarfield.chunkinghopper.feature.collector.model.Collector;

/*
    An event fired whenever a collector collects an item.

    Note: This event can run 1000s of times per tick depending on the workload,
    so avoid any heavy operations subject to this event. Do not use this to
    implement custom item stacking behaviour, register a stacking hook instead.
 */
public class PostCollectEvent extends Event {
    private static final HandlerList HANDLER_LIST = new HandlerList();

    private final Collector collector;
    private final ItemStack stack;
    private final int amountCollected;

    public PostCollectEvent(Collector collector, ItemStack stack, int amountCollected) {
        this.collector = collector;
        this.stack = stack;
        this.amountCollected = amountCollected;
    }

    public static HandlerList getHandlerList() {
        return HANDLER_LIST;
    }

    public Collector getCollector() {
        return collector;
    }

    public ItemStack getStack() {
        return stack;
    }

    public int getAmountCollected() {
        return amountCollected;
    }

    @Override
    public @NonNull HandlerList getHandlers() {
        return HANDLER_LIST;
    }
}