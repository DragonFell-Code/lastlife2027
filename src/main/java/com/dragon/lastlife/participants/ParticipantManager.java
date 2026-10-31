package com.dragon.lastlife.participants;

import live.qsmc.quipt.core.data.JsonSerializable;
import live.qsmc.quipt.core.data.Metadata;
import live.qsmc.quipt.paper.api.players.PaperPlayer;
import org.json.JSONObject;

public class ParticipantManager {

    public void lives(PaperPlayer player, int lives){
        player.metadata.put("lives", lives);
    }

    public int lives(PaperPlayer player){
        Metadata metadata = player.metadata;
        if(metadata.get("lives") == null){
            metadata.put("lives", 3);
        }
        return metadata.value("lives", Integer.class);
    }

    public Settings settings(PaperPlayer player){
        Metadata metadata = player.metadata;
        if(metadata.get("settings") == null){
            metadata.put("settings", new Settings().json());
        }
        Object value = metadata.value("settings", Object.class);
        Metadata settings = value instanceof JSONObject json ? Metadata.of(json) : (value instanceof Metadata data ? data : null);
        return settings == null ? new Settings() : new Settings(settings.json());
    }

    public void settings(PaperPlayer player, Settings settings){
        player.metadata.put("settings", settings.json());
    }

    public void initialize(PaperPlayer player) {
        settings(player);
        lives(player);
        participant(player);
    }

    public boolean participant(PaperPlayer player){
        Metadata metadata = player.metadata;
        if(metadata.get("participant") == null){
            metadata.put("participant", true);
        }
        return metadata.value("participant", Boolean.class);
    }

    public void participant(PaperPlayer player, boolean value){
        player.metadata.put("participant", value);
    }

    public void spectate(PaperPlayer player) {
    }

    public static class Settings implements JsonSerializable {

        public boolean boogey_boss_bar = false;
        public boolean boogey_particles = true;

        public Settings(JSONObject json) {
            fromJson(json);
        }

        public Settings(){

        }
    }
}
