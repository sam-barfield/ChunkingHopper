package com.sambarfield.chunkinghopper.core.model;

import net.kyori.adventure.text.Component;

public record Result(boolean allowed, Component reason) {

    public static Result allow() {
        return new Result(true, null);
    }

    public static Result denied(Component reason) {
        return new Result(false, reason);
    }
}
