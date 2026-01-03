package sambarfield.com.chunkingHopper.command;

import com.mojang.brigadier.tree.LiteralCommandNode;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.plugin.lifecycle.event.types.LifecycleEvents;
import sambarfield.com.chunkingHopper.ChunkingHopper;
import sambarfield.com.chunkingHopper.command.subcommands.GiveCommand;
import sambarfield.com.chunkingHopper.command.subcommands.ReloadCommand;
import sambarfield.com.chunkingHopper.config.constants.Permissions;

public class MainCommand {
    public static void registerCommands(ChunkingHopper plugin) {
        LiteralCommandNode<CommandSourceStack> buildCommand = Commands.literal("chunkinghopper")
                .requires(sender -> Permissions.MANAGE.has(sender.getSender()))
                .then(GiveCommand.createCommand(plugin))
                .then(ReloadCommand.createCommand(plugin))
                .build();

        plugin.getLifecycleManager().registerEventHandler(LifecycleEvents.COMMANDS,
                commands -> commands.registrar().register(buildCommand, "Chunking Hopper Main Command"));
    }
}
