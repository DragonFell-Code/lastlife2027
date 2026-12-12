package com.dragon.lastlife.listeners;

import com.dragon.lastlife.LastLife;
import com.dragon.lastlife.bot.LastLifeBot;
import com.dragon.lastlife.participants.ParticipantManager;
import live.qsmc.quipt.core.data.Metadata;
import live.qsmc.quipt.core.discord.embed.Embed;
import live.qsmc.quipt.minecraft.utils.chat.MessageUtils;
import live.qsmc.quipt.paper.QuiptPaper;
import live.qsmc.quipt.paper.api.players.PaperPlayer;
import live.qsmc.quipt.paper.api.players.PaperPlayers;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextReplacementConfig;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Sound;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.awt.*;


public class PlayerListener implements Listener {

    //Do not call until after Integration is initialized.
    private ParticipantManager manager = null;


    public PlayerListener(JavaPlugin lastLife) {
        lastLife.getServer().getPluginManager().registerEvents(this, lastLife);
    }


    private ParticipantManager manager() {
        if (manager == null)
            manager = LastLife.instance().participants();
        return manager;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        //Initialize players. If player has joined before, this just loads their data. If the player hasn't been registered before, it sets default values.
        Player player = event.getPlayer();
        manager().initialize(player);
        manager().save();
        Component welcome = Component.text("[LL4EL]", NamedTextColor.YELLOW).append(Component.text(" Welcome to Last Life for Extra Life session ", NamedTextColor.AQUA)).append(Component.text(LastLife.instance().sessions().get().name(), NamedTextColor.YELLOW)).append(Component.text("!", NamedTextColor.AQUA));
        event.getPlayer().sendMessage(welcome);
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent e) {
        Player player = e.getPlayer();

        //test

//        PaperPlayers paperPlayers = QuiptPaper.instance().integration().players();
//        PaperPlayer paperPlayer = paperPlayers.of(player);
//
//        int lives = paperPlayer.metadata.value("lives", Integer.class) - 1;
//
//        paperPlayer.metadata.put("lives", lives - 1);
//        paperPlayers.save();


        //end test


        if (!manager().participant(player)) return;
        int lives = manager().lives(player) - 1;
        manager().lives(player, lives);


        Component message = e.deathMessage();
        if (message == null) return; // Death message was suppressed

        Component customName = e.getPlayer().customName();

        e.deathMessage(message.replaceText(
                TextReplacementConfig.builder()
                        .matchLiteral(e.getPlayer().getName())
                        .replacement(customName)
                        .build()
        ));
        LastLife.instance().sessions().get().death(e);
        Embed.Builder embed = new Embed.Builder().title(e.getPlayer().getName() + " has died!")
                .description(MessageUtils.plainText(message))
                .thumbnail("https://mc-api.io/render/FULL/" + e.getPlayer().getName() + "/JAVA?size=256");
        switch (lives) {
            case 0 -> embed.field("Status", "They have lost all their lives and are now spectating.", true)
                    .color(new Color(0x737373));
            case 1 -> embed.field("Status", "They have 1 life left", true)
                    .color(new Color(0xE34747));
            case 2 -> embed.field("Status", "They have 2 lives left", true)
                    .color(new Color(0xFFF625));
            default -> embed.field("Status", "They have " + lives + " lives left", true)
                    .color(new Color(0x5CE347));
        }
        if (lives <= 0) {
            manager().spectate(player);

        }
        LastLife.bot.send(LastLifeBot.FeedType.DEATH, embed);
        if(lives <= 0){
            e.setCancelled(true);
            e.getPlayer().setHealth(e.getPlayer().getHealthScale());
            e.getPlayer().setGameMode(GameMode.SPECTATOR);
            e.getPlayer().getWorld().strikeLightningEffect(e.getPlayer().getLocation());
            for(Player p : Bukkit.getOnlinePlayers()){
                p.playSound(p.getLocation(), Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1.0f, 1.0f);
                p.sendMessage(Component.text(e.getPlayer().getName() + " has been eliminated.", NamedTextColor.RED));
            }
        }
    }
}
