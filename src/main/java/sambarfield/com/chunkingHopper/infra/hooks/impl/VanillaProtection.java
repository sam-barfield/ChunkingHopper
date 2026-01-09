package sambarfield.com.chunkingHopper.infra.hooks.impl;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import sambarfield.com.chunkingHopper.api.provider.ProtectionHook;
import sambarfield.com.chunkingHopper.core.model.Result;

public class VanillaProtection implements ProtectionHook {

    @Override
    public Result canAccess(Player player, Location location) {
        // In vanilla, there are no claims, so you can generally access everything.
        // You could add spawn protection checks here if you wanted.
        return Result.allow();
    }

    @Override
    public Result isSameRegion(Location locA, Location locB) {
        if (locA.getWorld().equals(locB.getWorld()))
            return Result.allow();

        return Result.denied(Component.text("Cannot link across worlds.").color(NamedTextColor.RED));
    }

    @Override
    public boolean isValidLocation(Location location) {
        // Every location in the world is valid in Vanilla
        return true;
    }
}
