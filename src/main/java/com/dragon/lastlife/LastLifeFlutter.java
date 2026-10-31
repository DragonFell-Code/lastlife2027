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
            PaperPlayer player = LastLife.instance().integration().players().of(bukkitPlayer);
            ParticipantManager participants = LastLife.instance().participants();
            if(participants.participant(player)){
                if(participants.lives(player) <= 0 && bukkitPlayer.getGameMode() == GameMode.SURVIVAL){
                    bukkitPlayer.setGameMode(GameMode.SPECTATOR);
                }
            }
        }
        return true;
    }
}
