package sambarfield.com.chunkingHopper.config.constants;

import org.bukkit.permissions.Permissible;

public enum Permissions {
    MANAGE("chunkinghopper.manage");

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
