/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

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
