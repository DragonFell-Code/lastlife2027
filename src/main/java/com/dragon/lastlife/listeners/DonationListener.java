package com.dragon.lastlife.listeners;

import com.dragon.lastlife.LastLife;
import com.dragon.lastlife.bot.LastLifeBot;
import live.qsmc.quipt.core.charity.ProcessResult;
import live.qsmc.quipt.core.charity.el.ExtraLifeDonation;
import live.qsmc.quipt.core.charity.el.ExtraLifePlatform;
import live.qsmc.quipt.core.charity.event.DonationUpdateEvent;
import live.qsmc.quipt.core.charity.event.DonationUpdateListener;
import live.qsmc.quipt.core.discord.embed.Embed;
import net.dv8tion.jda.api.EmbedBuilder;

import java.awt.*;

public class DonationListener extends DonationUpdateListener<ExtraLifePlatform, ExtraLifeDonation> {

    @Override
    public void handle(DonationUpdateEvent<ExtraLifePlatform, ExtraLifeDonation> event) {
        for(ProcessResult<ExtraLifeDonation> result : event.data().donations()){
            if(result.type().equals(ProcessResult.Type.SUCCESS)) {
                LastLife.bot.send(LastLifeBot.FeedType.DONATION, new Embed.Builder()
                                .title("Donation Processed!")
                                .description("A new donation of " + result.donation().amount() + " from " + result.donation().donor() + "processed.")
                                .color(new Color(0x49C3DE))
                    );
            }
        }

    }
}
