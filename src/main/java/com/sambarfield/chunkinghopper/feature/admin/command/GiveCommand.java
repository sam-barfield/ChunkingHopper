/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.feature.admin.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.arguments.IntegerArgumentType;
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
import org.bukkit.inventory.ItemStack;
import com.sambarfield.chunkinghopper.core.constant.Permissions;
import com.sambarfield.chunkinghopper.feature.collector.item.CollectorItem;
import com.sambarfield.chunkinghopper.feature.linking.item.LinkerItem;
import com.sambarfield.chunkinghopper.infra.config.ConfigurationService;

import java.util.function.Supplier;

public class GiveCommand {

    public static LiteralArgumentBuilder<CommandSourceStack> createCommand(Supplier<ConfigurationService> configServiceProvider,
                                                                           Supplier<CollectorItem> collectorItemProvider, Supplier<LinkerItem> linkerItemProvider) {
        return Commands.literal("give")
                .requires(sender -> Permissions.GIVE.has(sender.getSender()))
                .then(Commands.argument("item", StringArgumentType.word())
                        .suggests((ctx, builder) -> {
                            builder.suggest("collector");
                            builder.suggest("linker");
                            return builder.buildFuture();
                        })
                        .executes(ctx -> runGiveCommandNoPlayer(ctx, configServiceProvider.get(), collectorItemProvider.get(), linkerItemProvider.get(), 1))
                        .then(Commands.argument("amount", IntegerArgumentType.integer())
                                .executes(ctx -> runGiveCommandNoPlayer(ctx, configServiceProvider.get(), collectorItemProvider.get(), linkerItemProvider.get(), null))
                        )
                        .then(Commands.argument("player", ArgumentTypes.player())
                                .executes(ctx -> runGiveCommand(ctx, configServiceProvider.get(), collectorItemProvider.get(), linkerItemProvider.get(), 1))
                                .then(Commands.argument("amount", IntegerArgumentType.integer())
                                        .executes(ctx -> runGiveCommand(ctx, configServiceProvider.get(), collectorItemProvider.get(), linkerItemProvider.get(), null))
                                )
                        )
                );
    }

    private static int runGiveCommandNoPlayer(CommandContext<CommandSourceStack> ctx, ConfigurationService configService,
                                              CollectorItem collectorItem, LinkerItem linkerItem, Integer defaultAmount) {
        if (!(ctx.getSource().getSender() instanceof Player player)) {
            ctx.getSource().getSender().sendMessage(configService.getMessages().general().error().playerOnlyCmd());
            return 0;
        }

        return handleGive(ctx, player, configService, collectorItem, linkerItem, defaultAmount);
    }

    private static int runGiveCommand(CommandContext<CommandSourceStack> ctx, ConfigurationService configService,
                                      CollectorItem collectorItem, LinkerItem linkerItem, Integer defaultAmount) {
        try {
            final PlayerSelectorArgumentResolver targetResolver = ctx.getArgument("player", PlayerSelectorArgumentResolver.class);
            // Assuming resolve returns a list, getting first
            final Player target = targetResolver.resolve(ctx.getSource()).getFirst();

            return handleGive(ctx, target, configService, collectorItem, linkerItem, defaultAmount);
        } catch (CommandSyntaxException e) {
            ctx.getSource().getSender().sendMessage(configService.getMessages().general().error().playerNotFound());
            return 0;
        }
    }

    private static int handleGive(CommandContext<CommandSourceStack> ctx, Player player, ConfigurationService configService,
                                  CollectorItem collectorItem, LinkerItem linkerItem, Integer defaultAmount) {
        String itemType = ctx.getArgument("item", String.class);
        Integer amount = defaultAmount;
        if (amount == null) {
            amount = ctx.getArgument("amount", Integer.class);
        }

        ItemStack item;
        if (itemType.equals("collector")) {
            item = collectorItem.create(1);
        } else if (itemType.equals("linker")) {
            item = linkerItem.create();
        } else {
            player.sendMessage(configService.getMessages().general().error().invalidItemType());
            return 0;
        }

        if (amount != null && amount <= 64 && amount >= 1) {
            item.setAmount(amount);
        } else {
            player.sendMessage(configService.getMessages().general().error().invalidAmount());
            return 0;
        }

        player.getInventory().addItem(item);
        player.sendMessage(configService.parse(configService.getMessages().general().itemGiven(),
                Placeholder.unparsed("amount", amount.toString()),
                Placeholder.unparsed("item_type", itemType),
                Placeholder.unparsed("player_name", player.getName())));

        return Command.SINGLE_SUCCESS;
    }

}
