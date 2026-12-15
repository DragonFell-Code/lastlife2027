package com.dragon.lastlife.commands;

import com.dragon.lastlife.LastLife;
import com.dragon.lastlife.config.DefaultConfig;
import com.dragon.lastlife.participants.ParticipantManager;
import com.dragon.lastlife.sessions.Session;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import live.qsmc.quipt.minecraft.utils.chat.MessageUtils;
import live.qsmc.quipt.paper.commands.PaperCommandExecutor;
import org.bukkit.Bukkit;

import java.io.IOException;

public class BoogeyCommand extends PaperCommandExecutor {


    public BoogeyCommand(LastLife plugin) {
        super(plugin, "boogey");

    }

    @Override
    public LiteralArgumentBuilder<CommandSourceStack> arguments() {
        return literal(name()).executes(this::showUsage)
                .then(literal("roll")
                        .executes(this::roll)
                        .then(argument("amount", IntegerArgumentType.integer(1))
                                .executes(this::roll)))
                .then(literal("approve")
                        .executes(this::approve));
    }

    private int roll(CommandContext<CommandSourceStack> context) {
        ParticipantManager participantManager = LastLife.instance().participants();
        try {
            participantManager.boogies().roll(context.getArgument("amount", Integer.class));
        } catch (IllegalArgumentException ex){
            //todo set this to whatever is in the queue
            participantManager.boogies().roll(1);
        }
        return 1;
    }

    private int approve(CommandContext<CommandSourceStack> context) {
        ParticipantManager participantManager = LastLife.instance().participants();
        participantManager.boogies().approve();
        return 1;
    }
}
