package sambarfield.com.chunkingHopper.command;

import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import sambarfield.com.chunkingHopper.ChunkingHopper;
import sambarfield.com.chunkingHopper.command.subcommands.GiveCommand;
import sambarfield.com.chunkingHopper.command.subcommands.ManageCommand;
import sambarfield.com.chunkingHopper.command.subcommands.ReloadCommand;

public class MainCommand {
    public static void registerCommands(ChunkingHopper plugin) {
        LiteralCommandNode<CommandSourceStack> buildCommand = Commands.literal("chunkinghopper")
                .then(GiveCommand.createCommand(plugin))
                .then(ReloadCommand.createCommand(plugin))
                .then(ManageCommand.createCommand(plugin))
                .build();

        plugin.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS,
                commands -> commands.registrar().register(buildCommand, "Chunking Hopper Main Command"));
    }
}
