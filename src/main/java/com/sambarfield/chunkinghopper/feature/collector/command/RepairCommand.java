/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.feature.collector.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.entity.Player;
import com.sambarfield.chunkinghopper.core.constant.Permissions;
import com.sambarfield.chunkinghopper.feature.collector.service.CollectorService;
import com.sambarfield.chunkinghopper.infra.config.ConfigurationService;

import java.util.function.Supplier;

public class RepairCommand {
    public static LiteralArgumentBuilder<CommandSourceStack> createCommand(Supplier<ConfigurationService> configServiceProvider, Supplier<CollectorService> collectorServiceProvider) {
        return Commands.literal("repair")
                .requires(sender -> Permissions.REPAIR.has(sender.getSender()))
                .executes(ctx -> runChunkRepairCommand(ctx, configServiceProvider.get(), collectorServiceProvider.get()));
    }

    private static int runChunkRepairCommand(CommandContext<CommandSourceStack> ctx, ConfigurationService configService, CollectorService collectorService) {
        if (!(ctx.getSource().getSender() instanceof Player player)) {
            ctx.getSource().getSender().sendMessage(configService.getMessages().general().error().playerOnlyCmd());
            return 0;
        }

        String resultMessage = collectorService.repairChunk(player.getChunk());
        player.sendMessage(Component.text(resultMessage).color(NamedTextColor.GRAY));

        return Command.SINGLE_SUCCESS;
    }
}
