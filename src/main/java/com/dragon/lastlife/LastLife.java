package com.dragon.lastlife;

import com.dragon.lastlife.bot.LastLifeBot;
import com.dragon.lastlife.listeners.DonationListener;
import com.dragon.lastlife.listeners.PlayerListener;
import com.dragon.lastlife.participants.ParticipantManager;
import live.qsmc.quipt.core.Quipt;
import live.qsmc.quipt.core.charity.el.ExtraLifePlatform;

public final class LastLife extends live.qsmc.quipt.paper.QuiptPlugin {


    private static LastLife instance;

    public static final LastLifeBot bot = new LastLifeBot();

    private final ParticipantManager participants = new ParticipantManager();


    @Override
    public void listeners() {
        new PlayerListener(this);
    }

    public void commands() {

    }

    public ParticipantManager participants() {
        return participants;
    }


    @Override
    public void enable() {
        LastLife.instance = this;
        Quipt.INSTANCE.enable(bot);
        ExtraLifePlatform charity = Quipt.INSTANCE.charities().initialize(integration(), "extralife", ExtraLifePlatform.class);
        integration.heartbeat().flutter(new LastLifeFlutter());

        Quipt.INSTANCE.events().register(new DonationListener());
        integration().players().save();
    }

    public static LastLife instance() {
        return instance;
    }

    //    @Override
//    public void enable() {
//        System.out.println("LastLife enabled");
//    }
}
