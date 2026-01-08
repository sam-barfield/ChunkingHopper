package sambarfield.com.chunkingHopper.feature.admin.command;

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
import sambarfield.com.chunkingHopper.core.constant.Permissions;
import sambarfield.com.chunkingHopper.feature.collector.item.CollectorItem;
import sambarfield.com.chunkingHopper.feature.linking.item.LinkerItem;
import sambarfield.com.chunkingHopper.infra.config.ConfigurationService;
import sambarfield.com.chunkingHopper.infra.config.model.MessageSettings;

import java.util.function.Supplier;

public class GiveCommand {

    public static LiteralArgumentBuilder<CommandSourceStack> createCommand(Supplier<ConfigurationService> configServiceProvider,
                                                                           Supplier<CollectorItem> collectorItemProvider, Supplier<LinkerItem> linkerItemProvider) {
        return Commands.literal("give")
            .requires(sender -> Permissions.GIVE.has(sender.getSender()))
            .then(Commands.argument("player", ArgumentTypes.player())
                .then(Commands.argument("item", StringArgumentType.word())
                    .executes(ctx -> runGiveCommand(ctx, configServiceProvider.get(), collectorItemProvider.get(), linkerItemProvider.get(), 1))
                    .suggests((ctx, builder) -> {
                        builder.suggest("collector");
                        builder.suggest("linker");
                        return builder.buildFuture();
                    })
                    .then(Commands.argument("amount", IntegerArgumentType.integer())
                        .executes(ctx -> runGiveCommand(ctx, configServiceProvider.get(), collectorItemProvider.get(), linkerItemProvider.get(), null))
                    )
                )
            );
    }

    private static int runGiveCommand(CommandContext<CommandSourceStack> ctx, ConfigurationService configService,
                                      CollectorItem collectorItem, LinkerItem linkerItem, Integer amountArg) {
        MessageSettings messages = configService.getConfig().messages();

        try {
            final PlayerSelectorArgumentResolver targetResolver = ctx.getArgument("player", PlayerSelectorArgumentResolver.class);
            // Assuming resolve returns a list, getting first
            final Player target = targetResolver.resolve(ctx.getSource()).getFirst();

            String itemType = ctx.getArgument("item", String.class);
            Integer amount = amountArg == null ? ctx.getArgument("amount", Integer.class) : amountArg;

            ItemStack item;
            if (itemType.equals("collector")) {
                item = collectorItem.create(1);

            } else if (itemType.equals("linker")) {
                item = linkerItem.create();

            } else {
                ctx.getSource().getSender().sendMessage(messages.get("invalidItemType")); // TODO use key
                return 0;
            }

            if (amount != null && amount <= 64 && amount >= 1) {
                item.setAmount(amount);
            } else {
                ctx.getSource().getSender().sendMessage(messages.get("invalidAmount")); // TODO use key
                return 0;
            }

            target.getInventory().addItem(item);
            ctx.getSource().getSender().sendMessage(messages.get("itemGiven", // TODO use key
                    Placeholder.unparsed("amount", amount.toString()),
                    Placeholder.unparsed("item_type", itemType),
                    Placeholder.unparsed("player_name", target.getName())));

            return Command.SINGLE_SUCCESS;
        } catch (CommandSyntaxException e) {
            ctx.getSource().getSender().sendMessage(messages.get("playerNotFound")); // TODO use key
            return 0;
        }
    }

}
