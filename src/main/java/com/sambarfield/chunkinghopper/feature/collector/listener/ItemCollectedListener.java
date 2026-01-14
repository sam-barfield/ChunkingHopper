/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.feature.collector.listener;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import com.sambarfield.chunkinghopper.api.event.PostCollectEvent;
import com.sambarfield.chunkinghopper.feature.effects.EffectService;

public class ItemCollectedListener implements Listener {

    @EventHandler
    public void onItemCollected(PostCollectEvent event) {
        // Record how much was collected by this collector for rate display
        event.getCollector().getStats().add(event.getAmountCollected());

        // Play collection effect
        EffectService.playCollectorPickupEffect(event.getCollector().getLocation());
    }
}
