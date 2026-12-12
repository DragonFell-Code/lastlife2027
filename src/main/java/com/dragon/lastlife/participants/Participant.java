package com.dragon.lastlife.participants;

import live.qsmc.quipt.minecraft.api.MinecraftPlayer;
import live.qsmc.quipt.paper.api.players.PaperPlayer;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.json.JSONObject;

import java.util.UUID;

public class Participant extends PaperPlayer {

    public Participant(Player player){
        super(player);
    }


    @Deprecated
    public Participant(JSONObject json) {
        super(json);
    }

    public Participant(UUID uuid) {
        super(uuid);
    }


//    UUID uuid;
//    int lives;
//    String team;


//    public Participant(Player player) {
//        super(player);
//    }
}
