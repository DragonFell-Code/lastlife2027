package com.dragon.lastlife.commands;

import com.dragon.lastlife.LastLife;
import com.dragon.lastlife.config.DefaultConfig;
import com.dragon.lastlife.participants.ParticipantManager;
import com.dragon.lastlife.sessions.Session;
import com.dragon.lastlife.sessions.SessionManager;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import io.papermc.paper.command.brigadier.CommandSourceStack;
import live.qsmc.quipt.minecraft.utils.chat.MessageUtils;
import live.qsmc.quipt.paper.commands.PaperCommandExecutor;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

import java.io.IOException;
import java.util.UUID;

public class SessionCommand extends PaperCommandExecutor {

    /*
    /session start
    /session pause
    /session end [final|true]
     */


    public SessionCommand(LastLife plugin) {
        super(plugin, "session");

    }

    @Override
    public LiteralArgumentBuilder<CommandSourceStack> arguments() {
        return literal(name()).executes(this::showUsage)
                .then(literal("start")
                        .executes(this::start))
                .then(literal("pause")
                        .executes(this::pause))
                .then(literal("resume")
                        .executes(this::resume))
                .then(literal("end")
                        .executes(this::end)
                        .then(argument("final", BoolArgumentType.bool())
                                .executes(this::end)));
    }

    private int pause(CommandContext<CommandSourceStack> context) {
        DefaultConfig config = integration().configs().config(DefaultConfig.class);
        config.status = LastLife.Status.PAUSED;
        config.save();
        Bukkit.broadcast(MessageUtils.get("lastlife.session.paused"));
        return 1;
    }

    private int start(CommandContext<CommandSourceStack> context) {
        try {
            Session session = LastLife.instance().sessions().create();
            session.save();
            DefaultConfig config = integration().configs().config(DefaultConfig.class);
            config.status = LastLife.Status.DURING;
            config.save();
            Bukkit.broadcast(MessageUtils.get("lastlife.session.start", session.name()));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return 1;
    }
    private int resume(CommandContext<CommandSourceStack> context) {
        DefaultConfig config = integration().configs().config(DefaultConfig.class);
        config.status = LastLife.Status.DURING;
        config.save();
        Bukkit.broadcast(MessageUtils.get("lastlife.session.resumed"));
        return 1;
    }

    private int end(CommandContext<CommandSourceStack> context) {
        DefaultConfig config = integration().configs().config(DefaultConfig.class);
        config.status = LastLife.Status.BEFORE;
        config.save();
        Bukkit.broadcast(MessageUtils.get("lastlife.session.ended"));
        return 1;
    }

}
