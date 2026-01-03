package sambarfield.com.chunkingHopper.command.subcommands;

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
import sambarfield.com.chunkingHopper.ChunkingHopper;

public class GiveCommand {

    public static LiteralArgumentBuilder<CommandSourceStack> createCommand(ChunkingHopper plugin) {
        return Commands.literal("give")
                .then(Commands.argument("player", ArgumentTypes.player())
                        .then(Commands.argument("item", StringArgumentType.word())
                                .suggests((ctx, builder) -> {
                                    builder.suggest("collector");
                                    builder.suggest("linker");
                                    return builder.buildFuture();
                                })
                                .then(Commands.argument("amount", IntegerArgumentType.integer())
                                        .executes(ctx -> runGiveCommand(ctx, plugin))
                                )
                        )
                );
    }

    private static int runGiveCommand(CommandContext<CommandSourceStack> ctx, ChunkingHopper plugin) {
        try {
            final PlayerSelectorArgumentResolver targetResolver = ctx.getArgument("player", PlayerSelectorArgumentResolver.class);
            final Player target = targetResolver.resolve(ctx.getSource()).getFirst();

            String itemType = ctx.getArgument("item", String.class);
            Integer amount = ctx.getArgument("amount", Integer.class);

            ItemStack item;
            if (itemType.equals("collector")) item = plugin.getItemManager().getCollectorItem().create(1);
            else if (itemType.equals("linker")) item = plugin.getItemManager().getLinkerItem().create();
            else {
                ctx.getSource().getSender().sendMessage(plugin.getMessage("invalidItemType"));
                return Command.SINGLE_SUCCESS;
            }

            if (amount != null && amount <= 64 && amount >= 1) item.setAmount(amount);
            else {
                ctx.getSource().getSender().sendMessage(plugin.getMessage("invalidAmount"));
                return Command.SINGLE_SUCCESS;
            }

            target.getInventory().addItem(item);
            ctx.getSource().getSender().sendMessage(plugin.getMessage("itemGiven",
                    Placeholder.unparsed("amount", amount.toString()),
                    Placeholder.unparsed("item_type", itemType),
                    Placeholder.unparsed("player_name", target.getName())
            ));

            return Command.SINGLE_SUCCESS;
        } catch (CommandSyntaxException e) {
            ctx.getSource().getSender().sendMessage(plugin.getMessage("playerNotFound"));
            return Command.SINGLE_SUCCESS;
        }
    }
}
