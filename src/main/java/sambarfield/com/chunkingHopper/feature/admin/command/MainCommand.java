package sambarfield.com.chunkingHopper.feature.admin.command;

import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import sambarfield.com.chunkingHopper.core.ChunkingHopper;
import sambarfield.com.chunkingHopper.feature.collector.command.ManageCommand;
import sambarfield.com.chunkingHopper.feature.collector.gui.CollectorMenuService;
import sambarfield.com.chunkingHopper.feature.collector.item.CollectorItem;
import sambarfield.com.chunkingHopper.feature.collector.service.CollectorService;
import sambarfield.com.chunkingHopper.feature.linking.item.LinkerItem;
import sambarfield.com.chunkingHopper.infra.config.ConfigurationService;

public class MainCommand {

    public static void registerCommands(ChunkingHopper plugin, CollectorService collectorService,
                                        ConfigurationService configService, CollectorItem collectorItem, LinkerItem linkerItem,
                                        Runnable reloadAction, CollectorMenuService menuService) {
        LiteralCommandNode<CommandSourceStack> buildCommand = Commands.literal("chunkinghopper")
                .then(GiveCommand.createCommand(configService, collectorItem, linkerItem))
                .then(ReloadCommand.createCommand(reloadAction))
                .then(ManageCommand.createCommand(collectorService, configService, menuService))
                .build();

        plugin.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS,
                commands -> commands.registrar().register(buildCommand, "Chunking Hopper Main Command"));
    }
}
