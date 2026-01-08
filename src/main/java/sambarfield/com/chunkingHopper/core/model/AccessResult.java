package sambarfield.com.chunkingHopper.core.model;

import net.kyori.adventure.text.Component;

public record AccessResult(boolean allowed, Component reason) {

    public static AccessResult allow() {
        return new AccessResult(true, null);
    }

    public static AccessResult denied(Component reason) {
        return new AccessResult(false, reason);
    }
}
