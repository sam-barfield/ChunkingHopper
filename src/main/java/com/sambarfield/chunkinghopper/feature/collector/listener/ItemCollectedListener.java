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
