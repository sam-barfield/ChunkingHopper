package sambarfield.com.chunkingHopper.command.subcommands;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import org.bukkit.entity.Player;
import sambarfield.com.chunkingHopper.ChunkingHopper;
import sambarfield.com.chunkingHopper.config.constants.Permissions;

public class ManageCommand {

    public static LiteralArgumentBuilder<CommandSourceStack> createCommand(ChunkingHopper plugin) {
        return Commands.literal("manage")
                .requires(sender -> Permissions.MANAGE.has(sender.getSender()))
                .then(Commands.argument("player", ArgumentTypes.player())
                    .requires(sender -> Permissions.ADMIN.has(sender.getSender()))
                    .executes(ctx -> runManageForPlayerCommand(ctx, plugin)
                ))
                .executes(ctx -> runManageCommand(ctx, plugin));
    }

    private static int runManageCommand(CommandContext<CommandSourceStack> ctx, ChunkingHopper plugin) {
        if (!(ctx.getSource().getSender() instanceof Player player)) {
            ctx.getSource().getSender().sendMessage(plugin.getMessage("playerOnlyCommand"));
            return 0;
        }

        plugin.getGuiManager().openCollectorManagerMenu(player);
        return Command.SINGLE_SUCCESS;
    }

    // Manage another player's collectors
    private static int runManageForPlayerCommand(CommandContext<CommandSourceStack> ctx, ChunkingHopper plugin) {
        if (!(ctx.getSource().getSender() instanceof Player player)) {
            ctx.getSource().getSender().sendMessage(plugin.getMessage("playerOnlyCommand"));
            return 0;
        }

        try {
            final PlayerSelectorArgumentResolver targetResolver = ctx.getArgument("player", PlayerSelectorArgumentResolver.class);
            final Player target = targetResolver.resolve(ctx.getSource()).getFirst();

            plugin.getGuiManager().openCollectorManagerMenu(target);

            return Command.SINGLE_SUCCESS;
        } catch (CommandSyntaxException e) {
            ctx.getSource().getSender().sendMessage(plugin.getMessage("playerNotFound"));
            return 0;
        }
    }
}
