package sambarfield.com.chunkingHopper.feature.admin.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import net.kyori.adventure.text.Component;
import sambarfield.com.chunkingHopper.core.constant.Permissions;
import sambarfield.com.chunkingHopper.infra.config.ConfigurationService;

public class ReloadCommand {

    public static LiteralArgumentBuilder<CommandSourceStack> createCommand(Runnable reloadAction) {
        return Commands.literal("reload")
                .requires(sender -> Permissions.RELOAD.has(sender.getSender()))
                .executes(ctx -> runReloadCommand(ctx, reloadAction));
    }

    private static int runReloadCommand(CommandContext<CommandSourceStack> ctx, Runnable reloadAction) {
        reloadAction.run();
        ctx.getSource().getSender().sendMessage(Component.text("ChunkingHopper reloaded."));
        return Command.SINGLE_SUCCESS;
    }
}
