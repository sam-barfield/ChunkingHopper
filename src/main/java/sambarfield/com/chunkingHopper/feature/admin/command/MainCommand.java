package sambarfield.com.chunkingHopper.feature.admin.command;

import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import sambarfield.com.chunkingHopper.core.ChunkingHopper;
import sambarfield.com.chunkingHopper.feature.collector.command.ManageCommand;
import sambarfield.com.chunkingHopper.feature.collector.command.RepairCommand;
import sambarfield.com.chunkingHopper.feature.collector.gui.CollectorMenuService;
import sambarfield.com.chunkingHopper.feature.collector.item.CollectorItem;
import sambarfield.com.chunkingHopper.feature.collector.service.CollectorService;
import sambarfield.com.chunkingHopper.feature.linking.item.LinkerItem;
import sambarfield.com.chunkingHopper.feature.trust.TrustService;
import sambarfield.com.chunkingHopper.feature.trust.command.TrustCommand;
import sambarfield.com.chunkingHopper.infra.config.ConfigurationService;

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
