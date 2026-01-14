/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.api.event;

import org.bukkit.Location;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;
import org.bukkit.inventory.ItemStack;
import com.sambarfield.chunkinghopper.feature.collector.model.Collector;

/*
    A cancellable event fired before a collector collects an item.

    Note: This event can run 1000s of times per tick depending on the workload,
    so avoid any heavy operations subject to this event. Do not use this to
    implement custom item stacking behaviour, register a stacking hook instead.

    If there are multiple collectors in a chunk, this event will fire for each of them.
 */
public class PreCollectEvent extends Event implements Cancellable {
    private static final HandlerList HANDLER_LIST = new HandlerList();
    private final Collector collector;
    private final ItemStack stack;
    private final Location location;
    private boolean cancelled;
    private int amountToCollect;

    public PreCollectEvent(Collector collector, ItemStack stack, Location location, int amountToCollect) {
        this.collector = collector;
        this.stack = stack;
        this.location = location;
        this.amountToCollect = amountToCollect;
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

    public Location getLocation() {
        return location;
    }

    public int getAmountToCollect() {
        return amountToCollect;
    }

    public void setAmountToCollect(int amountToCollect) {
        this.amountToCollect = amountToCollect;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLER_LIST;
    }

    @Override
    public boolean isCancelled() {
        return this.cancelled;
    }

    @Override
    public void setCancelled(boolean cancelled) {
        this.cancelled = cancelled;
    }
}