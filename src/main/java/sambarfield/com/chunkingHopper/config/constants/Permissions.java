package sambarfield.com.chunkingHopper.config.constants;

import org.bukkit.permissions.Permissible;

public enum Permissions {
    MANAGE("chunkinghopper.manage"),
    GIVE("chunkinghopper.give"),
    RELOAD("chunkinghopper.reload"),
    TELEPORT("chunkinghopper.teleport"),
    MANAGER_OTHERS("chunkinghopper.manage_others");

    private final String node;

    Permissions(String node) {
        this.node = node;
    }

    public String getNode() {
        return node;
    }

    public boolean has(Permissible permissible) {
        return permissible.hasPermission(this.node);
    }
}
