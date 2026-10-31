package com.dragon.lastlife.participants;

import live.qsmc.quipt.paper.api.players.PaperPlayer;
import org.bukkit.entity.Player;

import java.util.UUID;

public class Participant extends PaperPlayer {
    UUID uuid;
    int lives;
    String team;


    public Participant(Player player) {
        super(player);
    }
}
