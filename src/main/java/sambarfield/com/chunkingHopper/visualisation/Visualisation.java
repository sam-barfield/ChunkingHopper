package sambarfield.com.chunkingHopper.visualisation;

import org.bukkit.entity.Player;

public interface Visualisation {
    void render(Player player);

    // Used to check if we are toggling the same thing
    Object getSource();

    /*
        Used to determine whether a visualisation should be switched e.g. If two
        visuals of type 'collector' exist, when the second 'collector' visual is
        added, the previous one will be replaced with the new one. If the types
        differ, then the existing one will remain rendering and the new one will
        also be rendered.
    */
    String getType();
}
