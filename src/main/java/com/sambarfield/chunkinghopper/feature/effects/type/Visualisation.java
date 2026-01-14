package com.sambarfield.chunkinghopper.feature.effects.type;

import org.bukkit.entity.Player;

public interface Visualisation {
    void render(Player player);

    Object getSource();

    String getType();
}
