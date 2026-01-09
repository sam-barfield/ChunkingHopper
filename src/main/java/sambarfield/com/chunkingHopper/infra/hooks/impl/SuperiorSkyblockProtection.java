package sambarfield.com.chunkingHopper.infra.hooks.impl;

import com.bgsoftware.superiorskyblock.api.SuperiorSkyblockAPI;
import com.bgsoftware.superiorskyblock.api.events.PluginInitializeEvent;
import com.bgsoftware.superiorskyblock.api.island.Island;
import com.bgsoftware.superiorskyblock.api.island.IslandPrivilege;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import sambarfield.com.chunkingHopper.api.provider.ProtectionHook;
import sambarfield.com.chunkingHopper.core.ChunkingHopper;
import sambarfield.com.chunkingHopper.core.model.AccessResult;

public class SuperiorSkyblockProtection implements ProtectionHook, Listener {

    private IslandPrivilege accessPrivilege;

    @Override
    public void initialize(ChunkingHopper plugin) {
        registerPrivilege();
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    @EventHandler
    public void onPluginInit(PluginInitializeEvent e) {
        registerPrivilege();
    }

    private void registerPrivilege() {
        String privilegeName = "chunkinghopper_access";
        if (accessPrivilege == null) {

            IslandPrivilege privilege = null;

            try {
                privilege = IslandPrivilege.getByName(privilegeName);
            } catch(NullPointerException ignored) {}

            if (privilege != null) {
                this.accessPrivilege = privilege;
            } else {
                IslandPrivilege.register(privilegeName);
                this.accessPrivilege = IslandPrivilege.getByName(privilegeName);
            }
        }
    }

    // Check if a player has permission to access collectors for an island
    public AccessResult canAccess(Player player, Location location) {
        Island island = SuperiorSkyblockAPI.getIslandAt(location);
        if (island == null) return AccessResult.allow();

        if (island.hasPermission(player, accessPrivilege)) {
            return AccessResult.allow();
        }

        return AccessResult.denied(Component.text("You do not have permission on this island.").color(NamedTextColor.RED));
    }

    @Override
    public boolean isValidLocation(Location location) {
        return SuperiorSkyblockAPI.getIslandAt(location) != null;
    }

    @Override
    public AccessResult isSameRegion(Location locA, Location locB) {
        Island islandA = SuperiorSkyblockAPI.getIslandAt(locA);
        Island islandB = SuperiorSkyblockAPI.getIslandAt(locB);

        // Even neither location is islands then no problem from Skyblock
        if (islandA == null && islandB == null)
            return AccessResult.allow();

        // If one of them is, then they must be different regions
        if (islandA == null || islandB == null)
            return AccessResult.denied(Component.text("Cannot link outside an island.").color(NamedTextColor.RED));

        if (islandA.equals(islandB))
            return AccessResult.allow();

        return AccessResult.denied(Component.text("Cannot link across islands.").color(NamedTextColor.RED));
    }

    @Override
    public boolean isSpecificAt(Location location) {
        // We only override ownership if there is actually an island here.
        // If the location is in a Vanilla world/Spawn, island will be null,
        // and we return false.
        return SuperiorSkyblockAPI.getIslandAt(location) != null;
    }

}