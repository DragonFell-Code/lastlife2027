package com.dragon.lastlife;

import com.dragon.lastlife.commands.BoogeyCommand;
import com.dragon.lastlife.mail.Mailboxes;
import com.dragon.lastlife.bot.LastLifeBot;
import com.dragon.lastlife.commands.LabyrinthCommand;
import com.dragon.lastlife.commands.LifeCommand;
import com.dragon.lastlife.commands.SessionCommand;
import com.dragon.lastlife.config.DefaultConfig;
import com.dragon.lastlife.listeners.DonationListener;
import com.dragon.lastlife.listeners.PlayerListener;
import com.dragon.lastlife.participants.ParticipantManager;
import com.dragon.lastlife.sessions.SessionManager;
import live.qsmc.quipt.core.Quipt;
import live.qsmc.quipt.core.charity.el.ExtraLifePlatform;
import live.qsmc.quipt.core.config.factories.ConfigStringFactory;
import live.qsmc.quipt.core.config.factories.GenericFactory;
import live.qsmc.quipt.core.config.objects.ConfigString;
import live.qsmc.quipt.core.data.registries.Registries;
import live.qsmc.quipt.minecraft.utils.chat.MessageUtils;
import live.qsmc.quipt.paper.QuiptPaper;
import live.qsmc.quipt.paper.commands.PaperCommandExecutor;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.json.JSONObject;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

import static net.kyori.adventure.text.Component.text;

public final class LastLife extends live.qsmc.quipt.paper.QuiptPlugin {


    private static LastLife instance;

    public static final LastLifeBot bot = new LastLifeBot();

    private ParticipantManager participants;

    private SessionManager manager;


    @Override
    public void listeners() {
        new PlayerListener(this);
    }

    public void commands() {
        new PaperCommandExecutor.Builder(new LifeCommand(this)).setAliases("lives").register();
        new PaperCommandExecutor.Builder(new LabyrinthCommand(this)).setAliases("laby").register();
        new PaperCommandExecutor.Builder(new BoogeyCommand(this)).register();
        new PaperCommandExecutor.Builder(new SessionCommand(this)).register();
    }


    public ParticipantManager participants() {
        return participants;
    }


    @Override
    public void enable() {
        LastLife.instance = this;
        participants = new ParticipantManager();
//        Quipt.INSTANCE.enable(bot);
        integration.configs().factory(new ConfigStringFactory());
        integration.configs().register(DefaultConfig.class);
        ExtraLifePlatform charity = Quipt.INSTANCE.charities().initialize(integration(), "extralife", ExtraLifePlatform.class);
        integration.heartbeat().flutter(new LastLifeFlutter());

        Quipt.INSTANCE.events().register(new DonationListener());
        QuiptPaper.instance().players().save();

        MessageUtils.register("lastlife.welcome", text("LastLife", NamedTextColor.YELLOW)
                .append(text(" > ", NamedTextColor.GRAY))
                .append(text("Welcome to Last Life for Extra Life session ", NamedTextColor.AQUA))
                .append(text("[0]", NamedTextColor.YELLOW))
                .append(text("!", NamedTextColor.AQUA)));
        MessageUtils.register("lastlife.life.added", text("Player Manager", NamedTextColor.YELLOW)
                .append(text(" > ", NamedTextColor.GRAY)).append(text("[0]", NamedTextColor.YELLOW))
                .append(text(" has been given ", NamedTextColor.AQUA))
                .append(text("[1]", NamedTextColor.YELLOW))
                .append(text(" lives and now has ", NamedTextColor.AQUA))
                .append(text("[2]", NamedTextColor.YELLOW))
                .append(text(" total lives.", NamedTextColor.AQUA)));
        MessageUtils.register("lastlife.life.set", text("Player Manager", NamedTextColor.YELLOW)
                .append(text(" > ", NamedTextColor.GRAY))
                .append(text("[0]", NamedTextColor.YELLOW))
                .append(text(" has been set to ", NamedTextColor.AQUA))
                .append(text("[1]", NamedTextColor.YELLOW))
                .append(text(" lives.", NamedTextColor.AQUA)));
        MessageUtils.register("lastlife.session.start", text("Session", NamedTextColor.YELLOW)
                .append(text(" > ", NamedTextColor.GRAY))
                .append(text("Session ", NamedTextColor.AQUA).decorate(TextDecoration.BOLD))
                .append(text("[0]", NamedTextColor.YELLOW).decorate(TextDecoration.BOLD))
                .append(text(" has started!", NamedTextColor.AQUA).decorate(TextDecoration.BOLD)));
        MessageUtils.register("lastlife.session.paused", text("Session", NamedTextColor.YELLOW)
                .append(text(" > ", NamedTextColor.GRAY))
                .append(text("Session has been paused!", NamedTextColor.AQUA)));
        MessageUtils.register("lastlife.session.resumed", text("Session", NamedTextColor.YELLOW)
                .append(text(" > ", NamedTextColor.GRAY))
                .append(text("Session has been resumed!", NamedTextColor.AQUA)));
        MessageUtils.register("lastlife.session.ended", text("Session", NamedTextColor.YELLOW)
                .append(text(" > ", NamedTextColor.GRAY))
                .append(text("Session has ended!", NamedTextColor.AQUA)));
        MessageUtils.register("lastlife.boogie.preselect", text("Boogies", NamedTextColor.YELLOW)
                .append(text(" > ", NamedTextColor.GRAY))
                .append(text("[0]", NamedTextColor.YELLOW))
                .append(text(" boogies have been preselected: ", NamedTextColor.AQUA))
                .append(text("[1]", NamedTextColor.YELLOW))
                .append(text(".", NamedTextColor.AQUA)));
        MessageUtils.register("lastlife.boogie.cure", text("Boogies", NamedTextColor.YELLOW)
                .append(text(" > ", NamedTextColor.GRAY))
                .append(text("You've been selected as a boogie! In order to cure yourself you'll have to eliminate one of the other players remaining lives.", NamedTextColor.AQUA)));


        MessageUtils.save();

        // Initialize assembler service

        try {
            this.manager = new SessionManager(integration());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        JSONObject j = Registries.dump();
        try {
            Files.writeString(new File(("dump.json")).toPath(), j.toString(2));
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        Mailboxes.init(integration());

    }

    public SessionManager sessions() {
        return manager;
    }

    public static LastLife instance() {
        return instance;
    }


    public enum Status {
        BEFORE,
        DURING,
        AFTER,
        PAUSED, MINIGAME
    }

    //    @Override
//    public void enable() {
//        System.out.println("LastLife enabled");
//    }
}
