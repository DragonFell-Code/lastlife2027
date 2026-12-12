package com.dragon.lastlife.bot;


import com.dragon.lastlife.LastLife;
import com.dragon.lastlife.config.DefaultConfig;
import live.qsmc.quipt.core.discord.embed.Embed;
//import live.qsmc.quipt.discord.BotModule;
import net.dv8tion.jda.api.EmbedBuilder;
import net.dv8tion.jda.api.Permission;
import net.dv8tion.jda.api.entities.Guild;
import net.dv8tion.jda.api.entities.Role;
import net.dv8tion.jda.api.entities.channel.concrete.Category;
import net.dv8tion.jda.api.entities.channel.concrete.TextChannel;
import net.dv8tion.jda.api.utils.data.DataObject;

import java.awt.*;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class LastLifeBot /* extends BotModule */ {

    public final Map<Guild, FeedManager> feedCategoryMap = new HashMap<>();

    private String feedCategoryName;


//    @Override
    public void enable() {
//        super.enable();
        DefaultConfig config = LastLife.instance().integration().configs().config(DefaultConfig.class);
        feedCategoryName = config.debug_mode ? "Test Feeds" : "Feeds";
        String staffRoleName = config.staff_role_name;
//        for(Guild guild : jda().getGuilds()){
//            List<Role> roles = guild.getRolesByName(staffRoleName, true);
//
//            List<Category> categories = guild.getCategoriesByName(feedCategoryName, true);
//            if(!categories.isEmpty()) {
//                feedCategoryMap.put(guild, new FeedManager(categories.getFirst()));
//            } else {
//                Role role;
//                if(roles.isEmpty()){
//                    role = guild.createRole()
//                            .setName(staffRoleName)
//                            .setColor(new Color(0x7AD9EA))
//                            .complete();
//                } else {
//                    role = roles.getFirst();
//                }
//                Category category = guild.createCategory(feedCategoryName)
//                        .addPermissionOverride(guild.getPublicRole(), null, EnumSet.of(Permission.VIEW_CHANNEL))
//                        .addPermissionOverride(role, EnumSet.of(Permission.VIEW_CHANNEL, Permission.MESSAGE_SEND), null)
//                        .complete();
//                feedCategoryMap.put(guild, new FeedManager(category));
//            }
//        }
    }

//    @Override
    public String name() {
        return "The Gamemaster";
    }

//    @Override
    public String version() {
        return "1.0.0";
    }

//    @Override
    public String id() {
        return "llbot";
    }

    public void send(FeedType feedType, Embed.Builder embed) {
        switch (feedType) {
            case DEATH:
                for(Map.Entry<Guild, FeedManager> entry : feedCategoryMap.entrySet()) {
                    TextChannel deathFeed = entry.getValue().deathFeed;
                    if (deathFeed != null) {
                        deathFeed.sendMessageEmbeds(EmbedBuilder.fromData(DataObject.fromJson(embed.build().json().toString())).build()).queue();
                    }
                }
                break;
            case DONATION:
                for(Map.Entry<Guild, FeedManager> entry : feedCategoryMap.entrySet()) {
                    TextChannel donationFeed = entry.getValue().donationFeed;
                    if (donationFeed != null) {
                        donationFeed.sendMessageEmbeds(EmbedBuilder.fromData(DataObject.fromJson(embed.build().json().toString())).build()).queue();
                    }
                }
                break;
            case BOOGEY:
                for(Map.Entry<Guild, FeedManager> entry : feedCategoryMap.entrySet()) {
                    TextChannel boogeyFeed = entry.getValue().boogeyFeed;
                    if (boogeyFeed != null) {
                        boogeyFeed.sendMessageEmbeds(EmbedBuilder.fromData(DataObject.fromJson(embed.build().json().toString())).build()).queue();
                    }
                }
                break;
        }
    }

    public static class FeedManager {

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
