package sambarfield.com.chunkingHopper.feature.collector.command;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.Commands;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import org.bukkit.entity.Player;
import sambarfield.com.chunkingHopper.core.constant.Permissions;
import sambarfield.com.chunkingHopper.feature.collector.gui.CollectorMenuContext;
import sambarfield.com.chunkingHopper.feature.collector.gui.CollectorMenuService;
import sambarfield.com.chunkingHopper.feature.collector.service.CollectorService;
import sambarfield.com.chunkingHopper.infra.config.ConfigurationService;
import sambarfield.com.chunkingHopper.infra.config.model.MessageSettings;

public class ManageCommand {
    public static LiteralArgumentBuilder<CommandSourceStack> createCommand(CollectorService collectorService, ConfigurationService configService,
                                                                           CollectorMenuService menuService) {
        return Commands.literal("manage")
            .requires(sender -> Permissions.MANAGE.has(sender.getSender()))
            .then(Commands.argument("player", ArgumentTypes.player())
                .requires(sender -> Permissions.MANAGER_OTHERS.has(sender.getSender()))
                .executes(ctx -> runManageForPlayerCommand(ctx, configService, menuService)))
            .executes(ctx -> runManageCommand(ctx, configService, menuService));
    }

    private static int runManageCommand(CommandContext<CommandSourceStack> ctx, ConfigurationService configService,
                                        CollectorMenuService menuService) {
        MessageSettings messages = configService.getConfig().messages();

        if (!(ctx.getSource().getSender() instanceof Player player)) {
            ctx.getSource().getSender().sendMessage(messages.get("playerOnlyCommand")); //TODO use key
            return 0;
        }

        menuService.openManageMenu(CollectorMenuContext.manage(player, player));
        player.sendMessage(messages.get("Not implemented: Opening Manage Menu")); //TODO use key
        return Command.SINGLE_SUCCESS;
    }

    // Manage another player's collectors
    private static int runManageForPlayerCommand(CommandContext<CommandSourceStack> ctx, ConfigurationService configService,
                                                 CollectorMenuService menuService) {
        MessageSettings messages = configService.getConfig().messages();

        if (!(ctx.getSource().getSender() instanceof Player player)) {
            ctx.getSource().getSender().sendMessage(messages.get("playerOnlyCommand")); //TODO use key
            return 0;
        }

        try {
            final PlayerSelectorArgumentResolver targetResolver = ctx.getArgument("player", PlayerSelectorArgumentResolver.class);
            final Player target = targetResolver.resolve(ctx.getSource()).getFirst();

            menuService.openManageMenu(CollectorMenuContext.manage(player, target));
            player.sendMessage(messages.get("Not implemented: Opening Manage Menu for target " + target.getName())); // TODO use key

            return Command.SINGLE_SUCCESS;
        } catch (CommandSyntaxException e) {
            ctx.getSource().getSender().sendMessage(messages.get("playerNotFound")); // TODO use key
            return 0;
        }
    }
}
