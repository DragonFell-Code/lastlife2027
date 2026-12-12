package com.dragon.lastlife;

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
import live.qsmc.quipt.core.config.factories.GenericFactory;
import live.qsmc.quipt.core.config.objects.ConfigString;
import live.qsmc.quipt.core.data.registries.Registries;
import live.qsmc.quipt.minecraft.utils.chat.MessageUtils;
import live.qsmc.quipt.paper.assembler.AssemblerService;
import live.qsmc.quipt.paper.commands.PaperCommandExecutor;
import live.qsmc.quipt.paper.commands.executors.AssemblerCommand;
import net.kyori.adventure.text.Component;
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
        new PaperCommandExecutor.Builder(new LifeCommand(this)).register();
        new PaperCommandExecutor.Builder(new LabyrinthCommand(this)).setAliases("laby").register();
        try {
            new PaperCommandExecutor.Builder(new SessionCommand(this)).register();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }


    }



    public ParticipantManager participants() {
        return participants;
    }


    @Override
    public void enable() {
        LastLife.instance = this;
        participants = new ParticipantManager(integration());
//        Quipt.INSTANCE.enable(bot);
        integration.configs().factory(new GenericFactory<>(ConfigString.class));
        integration.configs().register(DefaultConfig.class);
        ExtraLifePlatform charity = Quipt.INSTANCE.charities().initialize(integration(), "extralife", ExtraLifePlatform.class);
        integration.heartbeat().flutter(new LastLifeFlutter());

        Quipt.INSTANCE.events().register(new DonationListener());
        integration().players().save();
        MessageUtils.register("lastlife.life.added", text("[0] has been given [1] lives and now has [2] total lives."));
        MessageUtils.register("lastlife.life.set", text("[0] has been set to [1] lives."));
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


    }

    public SessionManager sessions(){
        return manager;
    }

    public static LastLife instance() {
        return instance;
    }


    public enum Status {
        BEFORE,
        DURING,
        AFTER,
        MINIGAME
    }

    //    @Override
//    public void enable() {
//        System.out.println("LastLife enabled");
//    }
}
