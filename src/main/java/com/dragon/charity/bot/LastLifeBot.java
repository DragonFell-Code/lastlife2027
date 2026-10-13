package com.dragon.charity.bot;


import live.qsmc.quipt.discord.BotModule;
import live.qsmc.quipt.discord.api.guild.QuiptGuild;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.channel.concrete.Category;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LastLifeBot extends BotModule {

    public final Map<Guild, FeedManager> feedCategoryMap = new HashMap<>();

    @Override
    public void enable() {
        super.enable();
        for(Guild guild : jda().getGuilds()){
            List<Category> categories = guild.getCategoriesByName("Feeds", true);
            if(!categories.isEmpty()) {
                feedCategoryMap.put(guild, new FeedManager(categories.getFirst()));
            } else {
                feedCategoryMap.put(guild, new FeedManager(guild.createCategory("Feeds").complete()));
            }
        }
    }

    @Override
    public String name() {
        return "The Gamemaster";
    }

    @Override
    public String version() {
        return "1.0.0";
    }

    @Override
    public String id() {
        return "llbot";
    }

    public void send(FeedType feedType, EmbedBuilder embed) {
        switch (feedType) {
            case DEATH:
                for(Map.Entry<Guild, FeedManager> entry : feedCategoryMap.entrySet()) {
                    TextChannel deathFeed = entry.getValue().deathFeed;
                    if (deathFeed != null) {
                        deathFeed.sendMessageEmbeds(embed.build()).queue();
                    }
                }
                break;
            case DONATION:
                for(Map.Entry<Guild, FeedManager> entry : feedCategoryMap.entrySet()) {
                    TextChannel donationFeed = entry.getValue().donationFeed;
                    if (donationFeed != null) {
                        donationFeed.sendMessageEmbeds(embed.build()).queue();
                    }
                }
                break;
            case BOOGEY:
                for(Map.Entry<Guild, FeedManager> entry : feedCategoryMap.entrySet()) {
                    TextChannel boogeyFeed = entry.getValue().boogeyFeed;
                    if (boogeyFeed != null) {
                        boogeyFeed.sendMessageEmbeds(embed.build()).queue();
                    }
                }
                break;
        }
    }

    public class FeedManager {

        private TextChannel deathFeed;
        private TextChannel donationFeed;
        private TextChannel boogeyFeed;

        public FeedManager(Category feedsCategory) {
            if (!feedsCategory.getTextChannels().isEmpty()) {
                deathFeed = feedsCategory.getTextChannels().stream().filter(channel -> channel.getName().equals(FeedType.DEATH.id())).findFirst().orElse(null);
                donationFeed = feedsCategory.getTextChannels().stream().filter(channel -> channel.getName().equals(FeedType.DONATION.id())).findFirst().orElse(null);
                boogeyFeed = feedsCategory.getTextChannels().stream().filter(channel -> channel.getName().equals(FeedType.BOOGEY.id())).findFirst().orElse(null);
            } else {
                feedsCategory.createTextChannel(FeedType.DEATH.id()).queue(channel -> deathFeed = channel);
                feedsCategory.createTextChannel(FeedType.DONATION.id()).queue(channel -> donationFeed = channel);
                feedsCategory.createTextChannel(FeedType.BOOGEY.id()).queue(channel -> boogeyFeed = channel);
            }

        }

    }

    public enum FeedType {
        DEATH("death-feed"),
        DONATION("donation-feed"),
        BOOGEY("boogey-feed");

        private final String id;

        FeedType(String id) {
            this.id = id;
        }

        public String id() {
            return id;
        }
    }
}
