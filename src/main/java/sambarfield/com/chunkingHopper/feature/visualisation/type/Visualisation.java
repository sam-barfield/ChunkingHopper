package sambarfield.com.chunkingHopper.feature.visualisation.type;

import org.bukkit.entity.Player;

public interface Visualisation {
    void render(Player player);

    Object getSource();

    String getType();
}
