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
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import org.bukkit.entity.Player;
import com.sambarfield.chunkinghopper.core.constant.Permissions;
import com.sambarfield.chunkinghopper.feature.collector.gui.CollectorMenuContext;
import com.sambarfield.chunkinghopper.feature.collector.gui.CollectorMenuService;
import com.sambarfield.chunkinghopper.infra.config.ConfigurationService;

import java.util.function.Supplier;

public class ManageCommand {
    public static LiteralArgumentBuilder<CommandSourceStack> createCommand(Supplier<ConfigurationService> configServiceProvider,
                                                                           Supplier<CollectorMenuService> menuServiceProvider) {
        return Commands.literal("manage")
                .requires(sender -> Permissions.MANAGE.has(sender.getSender()))
                .then(Commands.argument("player", ArgumentTypes.player())
                        .requires(sender -> Permissions.MANAGER_OTHERS.has(sender.getSender()))
                        .executes(ctx -> runManageForPlayerCommand(ctx, configServiceProvider.get(), menuServiceProvider.get())))
                .executes(ctx -> runManageCommand(ctx, configServiceProvider.get(), menuServiceProvider.get()));
    }

    private static int runManageCommand(CommandContext<CommandSourceStack> ctx, ConfigurationService configService,
                                        CollectorMenuService menuService) {

        if (!(ctx.getSource().getSender() instanceof Player player)) {
            ctx.getSource().getSender().sendMessage(configService.getMessages().general().error().playerOnlyCmd());
            return 0;
        }

        menuService.openManageMenu(CollectorMenuContext.manage(player, player));
        return Command.SINGLE_SUCCESS;
    }

    // Manage another player's collectors
    private static int runManageForPlayerCommand(CommandContext<CommandSourceStack> ctx, ConfigurationService configService,
                                                 CollectorMenuService menuService) {
        if (!(ctx.getSource().getSender() instanceof Player player)) {
            ctx.getSource().getSender().sendMessage(configService.getMessages().general().error().playerOnlyCmd());
            return 0;
        }

        try {
            final PlayerSelectorArgumentResolver targetResolver = ctx.getArgument("player", PlayerSelectorArgumentResolver.class);
            final Player target = targetResolver.resolve(ctx.getSource()).getFirst();

            menuService.openManageMenu(CollectorMenuContext.manage(player, target));
            return Command.SINGLE_SUCCESS;
        } catch (CommandSyntaxException e) {
            player.sendMessage(configService.getMessages().general().error().playerNotFound());
            return 0;
        }
    }
}
