package sambarfield.com.chunkingHopper.command.subcommands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import sambarfield.com.chunkingHopper.ChunkingHopper;

public class ReloadCommand {

    public static LiteralArgumentBuilder<CommandSourceStack> createCommand(ChunkingHopper plugin) {
        return Commands.literal("reload").executes(ctx -> runReloadCommand(ctx, plugin));
    }

    private static int runReloadCommand(CommandContext<CommandSourceStack> ctx, ChunkingHopper plugin) {
        plugin.reloadPlugin();
        ctx.getSource().getSender().sendMessage("ChunkingHopper reloaded.");
        return Command.SINGLE_SUCCESS;
    }
}
