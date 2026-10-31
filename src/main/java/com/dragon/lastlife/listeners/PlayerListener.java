package com.dragon.lastlife.listeners;

import com.dragon.lastlife.LastLife;
import com.dragon.lastlife.participants.ParticipantManager;
import live.qsmc.quipt.paper.api.players.PaperPlayer;
import live.qsmc.quipt.paper.api.players.PaperPlayers;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

public class PlayerListener implements Listener {

    //Do not call until after Integration is initialized.
    private ParticipantManager manager = null;
    private PaperPlayers players = null;


    public PlayerListener(JavaPlugin lastLife) {
        lastLife.getServer().getPluginManager().registerEvents(this, lastLife);
    }

    public PaperPlayers players() {
        if (players == null)
            players = LastLife.instance().integration().players();
        return players;
    }

    private ParticipantManager manager() {
        if (manager == null)
            manager = LastLife.instance().participants();
        return manager;
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        //Initialize players. If player has joined before, this just loads their data. If the player hasn't been registered before, it sets default values.
        PaperPlayer player = players().of(event.getPlayer());
        manager().initialize(player);
        players().save();
    }

    @EventHandler
    public void onPlayerDeath(PlayerDeathEvent e) {
        PaperPlayer player = players().of(e.getPlayer());
        if (!manager().participant(player)) return;
        manager().lives(player, manager().lives(player) - 1);
        players().save();
        if (manager().lives(player) <= 0) {
            manager().spectate(player);
        }
    }
}
