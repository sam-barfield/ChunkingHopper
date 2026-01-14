/*
 * Copyright (c) 2026 Sam Barfield
 * - This file is part of the ChunkingHopper plugin.
 * - See the LICENSE file in the project root for full license details.
 * - Selling or sublicensing this code is strictly prohibited.
 */

package com.sambarfield.chunkinghopper.feature.admin.command;

import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import com.sambarfield.chunkinghopper.core.ChunkingHopper;
import com.sambarfield.chunkinghopper.feature.collector.command.ManageCommand;
import com.sambarfield.chunkinghopper.feature.collector.command.RepairCommand;
import com.sambarfield.chunkinghopper.feature.collector.gui.CollectorMenuService;
import com.sambarfield.chunkinghopper.feature.collector.item.CollectorItem;
import com.sambarfield.chunkinghopper.feature.collector.service.CollectorService;
import com.sambarfield.chunkinghopper.feature.linking.item.LinkerItem;
import com.sambarfield.chunkinghopper.feature.trust.TrustService;
import com.sambarfield.chunkinghopper.feature.trust.command.TrustCommand;
import com.sambarfield.chunkinghopper.infra.config.ConfigurationService;

import java.util.List;
import java.util.function.Supplier;

public class MainCommand {

    // TODO pass custom command context
    public static void registerCommands(ChunkingHopper plugin, Supplier<ConfigurationService> configServiceProvider,
                                        Supplier<CollectorItem> collectorItemProvider, Supplier<LinkerItem> linkerItemProvider,
                                        Runnable reloadAction, Supplier<CollectorMenuService> menuServiceProvider,
                                        Supplier<TrustService> trustServiceProvider, Supplier<CollectorService> collectorServiceProvider) {
        LiteralCommandNode<CommandSourceStack> buildCommand = Commands.literal("chunkinghopper")
                .then(GiveCommand.createCommand(configServiceProvider, collectorItemProvider, linkerItemProvider))
                .then(ReloadCommand.createCommand(reloadAction))
                .then(ManageCommand.createCommand(configServiceProvider, menuServiceProvider))
                .then(TrustCommand.createCommand(configServiceProvider, trustServiceProvider))
                .then(RepairCommand.createCommand(configServiceProvider, collectorServiceProvider))
                .build();

        plugin.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS,
                commands -> commands.registrar().register(buildCommand, "Chunking Hopper Main Command", List.of("chh")));
    }
}
