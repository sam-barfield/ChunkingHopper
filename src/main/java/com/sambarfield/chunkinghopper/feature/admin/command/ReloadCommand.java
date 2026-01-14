/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.feature.admin.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import net.kyori.adventure.text.Component;
import com.sambarfield.chunkinghopper.core.constant.Permissions;

public class ReloadCommand {

    public static LiteralArgumentBuilder<CommandSourceStack> createCommand(Runnable reloadAction) {
        return Commands.literal("reload")
                .requires(sender -> Permissions.RELOAD.has(sender.getSender()))
                .executes(ctx -> runReloadCommand(ctx, reloadAction));
    }

    private static int runReloadCommand(CommandContext<CommandSourceStack> ctx, Runnable reloadAction) {
        reloadAction.run();
        ctx.getSource().getSender().sendMessage(Component.text("ChunkingHopper reloaded."));
        return Command.SINGLE_SUCCESS;
    }
}
