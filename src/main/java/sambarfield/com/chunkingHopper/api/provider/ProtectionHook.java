package sambarfield.com.chunkingHopper.api.provider;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import sambarfield.com.chunkingHopper.core.ChunkingHopper;
import sambarfield.com.chunkingHopper.core.model.AccessResult;

/*
    Interface for protection checks
 */
public interface ProtectionHook {

    default void initialize(ChunkingHopper plugin) {}

    AccessResult canAccess(Player player, Location location);

    boolean isValidLocation(Location location);

    default boolean isSameRegion(Location locA, Location locB) {
        return true;
    }

    /**
     * @param location The location to check
     * @return true if this hook has a specific privilege system (like an island)
     *         at this specific location.
     */
    default boolean isSpecificAt(Location location) {
        return false;
    }
}
