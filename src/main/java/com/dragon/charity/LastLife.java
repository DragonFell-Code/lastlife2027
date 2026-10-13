package com.dragon.charity;

import com.dragon.charity.bot.LastLifeBot;
import com.dragon.charity.listeners.DonationListener;
import live.qsmc.quipt.core.Quipt;
import live.qsmc.quipt.core.QuiptIntegration;
import live.qsmc.quipt.core.charity.el.ExtraLifePlatform;
import live.qsmc.quipt.core.charity.event.DonationUpdateEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;

public final class LastLife extends live.qsmc.quipt.paper.QuiptPlugin {


    private static LastLife instance;

    public static final LastLifeBot bot = new LastLifeBot();


    @Override
    public void enable() {
        LastLife.instance = this;
        Quipt.INSTANCE.enable(bot);
        ExtraLifePlatform charity = Quipt.INSTANCE.charities().initialize(integration(), "extralife", ExtraLifePlatform.class);
        Quipt.INSTANCE.events().register(new DonationListener());

    }

    public static LastLife instance() {
        return instance;
    }

    //    @Override
//    public void enable() {
//        System.out.println("LastLife enabled");
//    }
}
