package com.dragon.lastlife;

import com.dragon.lastlife.participants.ParticipantManager;
import live.qsmc.quipt.core.heartbeat.flutter.Flutter;
import live.qsmc.quipt.paper.api.players.PaperPlayer;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.entity.Player;

public class LastLifeFlutter implements Flutter {


    @Override
    public boolean run() {
        for(Player bukkitPlayer : Bukkit.getOnlinePlayers()){
            ParticipantManager participants = LastLife.instance().participants();
            if(participants.participant(bukkitPlayer)){
                if(participants.lives(bukkitPlayer) <= 0 && bukkitPlayer.getGameMode() == GameMode.SURVIVAL){
                    Bukkit.getScheduler().runTaskLater(LastLife.instance(), () -> bukkitPlayer.setGameMode(GameMode.SPECTATOR),0);
                }
            }
        }
        return true;
    }
}
