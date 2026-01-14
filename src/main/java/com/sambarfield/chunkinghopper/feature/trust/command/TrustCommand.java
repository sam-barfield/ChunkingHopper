/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.feature.trust.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;
import com.sambarfield.chunkinghopper.core.constant.Permissions;
import com.sambarfield.chunkinghopper.feature.trust.TrustService;
import com.sambarfield.chunkinghopper.infra.config.ConfigurationService;

import java.util.function.Supplier;

// Manage access to players collectors
public class TrustCommand {
    public static LiteralArgumentBuilder<CommandSourceStack> createCommand(Supplier<ConfigurationService> configServiceProvider, Supplier<TrustService> trustServiceProvider) {
        return Commands.literal("trust")
                .requires(sender -> Permissions.MANAGE_TRUST.has(sender.getSender()))
                .then(Commands.argument("player", ArgumentTypes.player())
                        .executes(ctx -> runTrustPlayerCommandNoArg(ctx, configServiceProvider.get(), trustServiceProvider.get()))
                        .then(Commands.argument("access", StringArgumentType.word())
                                .suggests((ctx, builder) -> {
                                    builder.suggest("allow");
                                    builder.suggest("deny");
                                    return builder.buildFuture();
                                })
                                .executes(ctx -> runTrustPlayerCommand(ctx, configServiceProvider.get(), trustServiceProvider.get()))
                        )
                ).then(Commands.literal("reset")
                        .executes(ctx -> runTrustPlayerCommandReset(ctx, configServiceProvider.get(), trustServiceProvider.get()))
                );
    }

    private static int runTrustPlayerCommandNoArg(CommandContext<CommandSourceStack> ctx, ConfigurationService configService,
                                                  TrustService trustService) {
        if (!(ctx.getSource().getSender() instanceof Player player)) {
            ctx.getSource().getSender().sendMessage(configService.getMessages().general().error().playerOnlyCmd());
            return 0;
        }

        try {
            final PlayerSelectorArgumentResolver targetResolver = ctx.getArgument("player", PlayerSelectorArgumentResolver.class);
            final Player target = targetResolver.resolve(ctx.getSource()).getFirst();

            return handleTrust(ctx, configService, trustService, player, target, "allow");
        } catch (CommandSyntaxException e) {
            player.sendMessage(configService.getMessages().general().error().playerNotFound());
            return 0;
        }
    }

    private static int runTrustPlayerCommand(CommandContext<CommandSourceStack> ctx, ConfigurationService configService,
                                             TrustService trustService) {
        if (!(ctx.getSource().getSender() instanceof Player player)) {
            ctx.getSource().getSender().sendMessage(configService.getMessages().general().error().playerOnlyCmd());
            return 0;
        }

        try {
            final PlayerSelectorArgumentResolver targetResolver = ctx.getArgument("player", PlayerSelectorArgumentResolver.class);
            final Player target = targetResolver.resolve(ctx.getSource()).getFirst();

            String accessArg = ctx.getArgument("access", String.class);
            return handleTrust(ctx, configService, trustService, player, target, accessArg);
        } catch (CommandSyntaxException e) {
            player.sendMessage(configService.getMessages().general().error().playerNotFound());
            return 0;
        }
    }

    private static int runTrustPlayerCommandReset(CommandContext<CommandSourceStack> ctx, ConfigurationService configService,
                                                  TrustService trustService) {
        if (!(ctx.getSource().getSender() instanceof Player)) {
            ctx.getSource().getSender().sendMessage(configService.getMessages().general().error().playerOnlyCmd());
            return 0;
        }

        return resetTrust(ctx, configService, trustService);
    }

    private static int resetTrust(CommandContext<CommandSourceStack> ctx, ConfigurationService configService, TrustService trustService) {
        if (!(ctx.getSource().getSender() instanceof Player)) {
            ctx.getSource().getSender().sendMessage(configService.getMessages().general().error().playerOnlyCmd());
            return 0;
        }

        trustService.resetTrust(((Player) ctx.getSource().getSender()).getUniqueId());
        ctx.getSource().getSender().sendMessage(configService.getMessages().trust().trustResetSuccess());

        return Command.SINGLE_SUCCESS;
    }

    private static int handleTrust(CommandContext<CommandSourceStack> ctx, ConfigurationService configService,
                                   TrustService trustService, Player player, Player target, String accessArg) {
        if (target.getUniqueId().equals(player.getUniqueId())) {
            player.sendMessage(configService.getMessages().trust().trustingSelf());
            return 0;
        }

        boolean isTrusted = trustService.isTrusted(player.getUniqueId(), target.getUniqueId());

        if (accessArg.equals("allow")) {
            if (!isTrusted) {
                trustService.addTrust(player.getUniqueId(), target.getUniqueId());
                player.sendMessage(configService.parse(configService.getMessages().trust().trustSuccess(),
                        Placeholder.unparsed("player_name", target.getName())));
                return Command.SINGLE_SUCCESS;
            }

            player.sendMessage(configService.getMessages().trust().alreadyTrusted());
            return 0;
        }

        if (accessArg.equals("deny")) {
            if (isTrusted) {
                trustService.removeTrust(player.getUniqueId(), target.getUniqueId());
                player.sendMessage(configService.parse(configService.getMessages().trust().trustRemovedSuccess(),
                        Placeholder.unparsed("player_name", target.getName())));
                return Command.SINGLE_SUCCESS;
            }

            player.sendMessage(configService.getMessages().trust().alreadyNotTrusted());
            return 0;
        }

        player.sendMessage(configService.getMessages().trust().invalidTrustArg());
        return 0;
    }
}
