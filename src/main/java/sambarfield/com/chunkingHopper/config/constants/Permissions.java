package sambarfield.com.chunkingHopper.config.constants;

import org.bukkit.entity.Player;
import org.bukkit.permissions.Permissible;
import org.bukkit.permissions.PermissionAttachmentInfo;

public enum Permissions {
    MANAGE("chunkinghopper.manage"),
    GIVE("chunkinghopper.give"),
    RELOAD("chunkinghopper.reload"),
    TELEPORT("chunkinghopper.teleport"),
    MANAGER_OTHERS("chunkinghopper.manage_others"),
    MAX_COLLECTORS("chunkinghopper.max_collectors.");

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

    // Used to get the collector limit from max_collectors permission.
    // I made it generic so other nodes will work with it.
    public Integer getLimit(Player player, int defaultLimit) {
        if (player.isOp() || player.hasPermission(this.node + "unlimited")) {
            return Integer.MAX_VALUE;
        }

        int max = defaultLimit;

        for (PermissionAttachmentInfo attachment : player.getEffectivePermissions()) {
            String permission = attachment.getPermission();

            if (permission.startsWith(this.node)) {
                try {
                    String valueStr = permission.substring(this.node.length());
                    int value = Integer.parseInt(valueStr);

                    if (value > max) max = value;
                } catch (NumberFormatException ignored) {}
            }
        }

        return max;
    }
}
