package sambarfield.com.chunkingHopper.infra.hooks.impl;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import sambarfield.com.chunkingHopper.api.provider.ProtectionHook;
import sambarfield.com.chunkingHopper.core.model.AccessResult;

public class VanillaProtection implements ProtectionHook {

    @Override
    public AccessResult canAccess(Player player, Location location) {
        // In vanilla, there are no claims, so you can generally access everything.
        // You could add spawn protection checks here if you wanted.
        return AccessResult.allow();
    }

    @Override
    public boolean isValidLocation(Location location) {
        // Every location in the world is valid in Vanilla
        return true;
    }
}
