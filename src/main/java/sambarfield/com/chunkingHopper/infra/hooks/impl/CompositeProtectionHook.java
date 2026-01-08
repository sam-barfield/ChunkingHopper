package sambarfield.com.chunkingHopper.infra.hooks.impl;

import org.bukkit.Location;
import org.bukkit.entity.Player;
import sambarfield.com.chunkingHopper.api.provider.ProtectionHook;
import sambarfield.com.chunkingHopper.core.ChunkingHopper;
import sambarfield.com.chunkingHopper.core.model.AccessResult;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CompositeProtectionHook implements ProtectionHook {

    private final List<ProtectionHook> hooks = new ArrayList<>();

    @Override
    public void initialize(ChunkingHopper plugin) {
        // Initialise all protection hooks
        for (ProtectionHook hook : hooks) {
            hook.initialize(plugin);
        }
    }

    public void addHook(ProtectionHook hook) {
        this.hooks.add(hook);
    }

    public List<ProtectionHook> getHooks() {
        return Collections.unmodifiableList(hooks);
    }

    public boolean isEmpty() {
        return hooks.isEmpty();
    }

    @Override
    public AccessResult canAccess(Player player, Location location) {
        for (ProtectionHook hook : hooks) {
            AccessResult result = hook.canAccess(player, location);
            if (!result.allowed()) {
                return result;
            }
        }

        return AccessResult.allow();
    }

    @Override
    public boolean isValidLocation(Location location) {
        if (hooks.isEmpty())
            return true;

        for (ProtectionHook hook : hooks) {
            if (hook.isValidLocation(location)) {
                return true;
            }
        }

        return false;
    }

    @Override
    public AccessResult isSameRegion(Location locA, Location locB) {
        for (ProtectionHook hook : hooks) {
            AccessResult result = hook.isSameRegion(locA, locB);
            if (!result.allowed()) {
                return result;
            }
        }

        return AccessResult.allow();
    }

    @Override
    public boolean isSpecificAt(Location location) {
        for (ProtectionHook hook : hooks) {
            if (hook.isSpecificAt(location)) {
                return true;
            }
        }
        return false;
    }
}