package sambarfield.com.chunkingHopper.integration.hooks;

import com.bgsoftware.superiorskyblock.api.SuperiorSkyblockAPI;
import com.bgsoftware.superiorskyblock.api.events.PluginInitializeEvent;
import com.bgsoftware.superiorskyblock.api.island.Island;
import com.bgsoftware.superiorskyblock.api.island.IslandPrivilege;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import sambarfield.com.chunkingHopper.ChunkingHopper;

public class SuperiorSkyblockHook implements Listener {

    private static IslandPrivilege ACCESS_COLLECTORS;
    private boolean enabled = false;

    public SuperiorSkyblockHook(ChunkingHopper plugin) {
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    @EventHandler
    public void onPluginInit(PluginInitializeEvent e) {
        String privilegeName = "chunkinghopper_access";
        IslandPrivilege.register(privilegeName);
        ACCESS_COLLECTORS = IslandPrivilege.getByName(privilegeName);
        enabled = true;
    }

    // Check if a player has permission to access collectors for an island
    public boolean hasAccess(Player player, Location location) {
        Island island = SuperiorSkyblockAPI.getIslandAt(location);

        // Not on an island
        if (island == null) return true;

        // Allow if they own the island or have the privilege
        return island.hasPermission(player, ACCESS_COLLECTORS);
    }

    public boolean onAnIsland(Location location) {
        return SuperiorSkyblockAPI.getIslandAt(location) != null;
    }

    public boolean isEnabled() {
        return enabled;
    }
}
