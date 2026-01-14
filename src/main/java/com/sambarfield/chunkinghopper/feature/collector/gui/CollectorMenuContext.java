package com.sambarfield.chunkinghopper.feature.collector.gui;

import org.bukkit.entity.Player;
import com.sambarfield.chunkinghopper.feature.collector.model.Collector;

public record CollectorMenuContext(
        Player viewer,
        Player target,
        Collector collector,
        boolean manageMode
) {
    public static CollectorMenuContext start(Player viewer, Collector collector) {
        return new CollectorMenuContext(viewer, viewer, collector, false);
    }

    public static CollectorMenuContext manage(Player viewer, Player target) {
        return new CollectorMenuContext(viewer, target, null, true);
    }

    public CollectorMenuContext forCollector(Collector collector) {
        return new CollectorMenuContext(viewer, target, collector, manageMode);
    }
}