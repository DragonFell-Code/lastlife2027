package com.dragon.lastlife.commands;

import com.dragon.lastlife.LastLife;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import io.papermc.paper.command.brigadier.argument.ArgumentTypes;
import io.papermc.paper.command.brigadier.argument.resolvers.selector.PlayerSelectorArgumentResolver;
import live.qsmc.quipt.minecraft.utils.chat.MessageUtils;
import live.qsmc.quipt.paper.commands.PaperCommandExecutor;
import org.bukkit.entity.Player;

import java.util.List;

public class  LifeCommand extends PaperCommandExecutor {
    public LifeCommand(LastLife plugin) {
        super(plugin, "life");
    }

    @Override
    public LiteralArgumentBuilder<CommandSourceStack> arguments() {
        return literal(name()).executes(this::showUsage)
                .then(argument("targets", ArgumentTypes.players())
                        .executes(this::showUsage)
                        .then(literal("set")
                                .executes(this::showUsage)
                                .then(argument("amount", IntegerArgumentType.integer())
                                        .executes(this::set)))
                        .then(literal("add")
                                .executes(this::showUsage)
                                .then(argument("amount", IntegerArgumentType.integer())
                                        .executes(this::add))));
    }

    private int add(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        List<Player> targets = resolveTargets(context);
        int amount = context.getArgument("amount", Integer.class);
        for(Player target : targets){
            int lives = LastLife.instance().participants().lives(target);
            LastLife.instance().participants().lives(target, lives + amount);
            context.getSource().sendSuccess(MessageUtils.get("lastlife.life.added", target.getName(), amount, lives + amount));

        }
        LastLife.instance().participants().save();
        return 1;
    }

    private List<Player> resolveTargets(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        return context.getArgument("targets", PlayerSelectorArgumentResolver.class).resolve(context.getSource());
    }

    private int set(CommandContext<CommandSourceStack> context) throws CommandSyntaxException {
        List<Player> targets = resolveTargets(context);
        int amount = context.getArgument("amount", Integer.class);

        for(Player target : targets){
            LastLife.instance().participants().lives(target, amount);
            context.getSource().sendSuccess(MessageUtils.get("lastlife.life.set", target.getName(), amount));

        }
        LastLife.instance().participants().save();

        return 1;
    }
}
