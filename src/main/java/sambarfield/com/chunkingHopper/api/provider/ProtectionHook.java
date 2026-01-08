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

    //
    boolean isValidLocation(Location location);

    // Collector can only link to a storage medium in the same region. In vanilla, this checks the two locations are in the same world.
    // For Skyblock, this checks if the two locations are on the same island.
    default AccessResult isSameRegion(Location locA, Location locB) {
        return AccessResult.allow();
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
