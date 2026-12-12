package com.dragon.lastlife.participants;

import com.dragon.lastlife.LastLife;
import live.qsmc.quipt.core.Quipt;
import live.qsmc.quipt.core.QuiptIntegration;
import live.qsmc.quipt.core.config.objects.ConfigObject;
import live.qsmc.quipt.core.data.JsonSerializable;
import live.qsmc.quipt.core.utils.TaskScheduler;
import live.qsmc.quipt.minecraft.api.PlayerManager;
import live.qsmc.quipt.minecraft.utils.chat.MessageUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.UUID;

import static net.kyori.adventure.text.Component.text;

public class ParticipantManager extends PlayerManager<Player, Participant> {


    private BoogeyManager boogeyManager = new BoogeyManager();


    public ParticipantManager(QuiptIntegration integration) {
        super(Participant::new, Participant::new, new ConfigObject.Factory<>() {
            @Override
            public String getClassName() {
                return Participant.class.getName();
            }

            @Override
            @Deprecated
            public Participant createFromJson(QuiptIntegration integration, JSONObject json) {
                return new Participant(json);
            }
        });
    }

    //    PaperPlayers manager;
//
//    public ParticipantManager(PaperPlayers manager){
//        this.manager = manager;
//    }
//
    public void lives(OfflinePlayer offlinePlayer, int lives) {
        Participant player = of(offlinePlayer.getUniqueId());
        player.metadata.put("lives", lives);
        config().players.put(player);

        save();
        if (participant(offlinePlayer) && offlinePlayer.isOnline() && offlinePlayer.getPlayer() != null) {
            Player onlinePlayer = offlinePlayer.getPlayer();
            TextComponent name = text(onlinePlayer.getName());
            switch (lives) {
                case 1 -> name = name.color(NamedTextColor.RED);
                case 2 -> name = name.color(NamedTextColor.YELLOW);
                case 3 -> name = name.color(NamedTextColor.GREEN);
                default -> name = name.color(NamedTextColor.GRAY);
            }
            onlinePlayer.playerListName(name);
            onlinePlayer.customName(name);
            onlinePlayer.displayName(name);
            onlinePlayer.setCustomNameVisible(true);
        }
    }

    public int lives(OfflinePlayer bukkitPlayer) {
        Participant player = of(bukkitPlayer.getUniqueId());
        JSONObject metadata = player.metadata;
        if (!metadata.has("lives")) {
            metadata.put("lives", 3);
        }

        return metadata.getInt("lives");
    }

    public Settings settings(OfflinePlayer bukkitPlayer) {
        Participant player = of(bukkitPlayer.getUniqueId());
        JSONObject metadata = player.metadata;
        if (!metadata.has("settings")) {
            metadata.put("settings", new Settings().json());
        }
        Object value = metadata.get("settings");
        JSONObject settings = value instanceof JSONObject json ? json : null;
        return settings == null ? new Settings() : new Settings(settings);
    }

    public void settings(OfflinePlayer bukkitPlayer, Settings settings) {
        Participant player = of(bukkitPlayer.getUniqueId());
        player.metadata.put("settings", settings.json());
        save();
    }

    public void initialize(OfflinePlayer bukkitPlayer) {
        settings(bukkitPlayer);
        lives(bukkitPlayer, lives(bukkitPlayer));
        participant(bukkitPlayer);
        boogey(bukkitPlayer);
        save();
    }

    public boolean participant(OfflinePlayer bukkitPlayer) {
        Participant player = of(bukkitPlayer.getUniqueId());
        JSONObject metadata = player.metadata;
        if (!metadata.has("participant")) {
            metadata.put("participant", true);
            save();
        }
        return metadata.getBoolean("participant");
    }

    public void participant(OfflinePlayer bukkitPlayer, boolean value) {
        Participant player = of(bukkitPlayer.getUniqueId());
        player.metadata.put("participant", value);
        save();
    }

    public boolean boogey(OfflinePlayer offlinePlayer) {
        Participant player = of(offlinePlayer.getUniqueId());
        JSONObject metadata = player.metadata;
        if (!metadata.has("boogey")) {
            metadata.put("boogey", false);
        }
        return metadata.getBoolean("boogey");
    }

    public void boogey(OfflinePlayer offlinePlayer, boolean value) {
        Participant player = of(offlinePlayer.getUniqueId());
        player.metadata.put("boogey", value);
        save();
        if(offlinePlayer.isOnline() && offlinePlayer.getPlayer() != null){
            offlinePlayer.getPlayer().sendMessage(MessageUtils.get("lastlife.boogie.cure"));
        }
    }

    public void spectate(OfflinePlayer player) {
    }

    public BoogeyManager boogies() {
        return boogeyManager;
    }

    public static class Settings implements JsonSerializable {

        public boolean boogey_boss_bar = false;
        public boolean boogey_particles = true;

        public Settings(JSONObject json) {
            fromJson(json);
        }

        public Settings() {

        }
    }

    public class BoogeyManager {

        private static final int MAX_SELECT_ATTEMPTS = 10;
        List<OfflinePlayer> preselectedBoogies = new ArrayList<>();

        private BoogeyManager() {

        }

        public void roll(int amount) {
            preselectedBoogies.clear();
            int attempt = 0;
            while (preselectedBoogies.size() < amount && attempt < MAX_SELECT_ATTEMPTS) {
                OfflinePlayer offlinePlayer = Bukkit.getOfflinePlayers()[new Random().nextInt(Bukkit.getOfflinePlayers().length)];
                if (!preselectedBoogies.contains(offlinePlayer) &&
                        participant(offlinePlayer) &&
                        !boogey(offlinePlayer) &&
                        lives(offlinePlayer) > 1) {
                    preselectedBoogies.add(offlinePlayer);
                }
                attempt = attempt + 1;
            }
            Component textList = text("");
            Component nextName = text("");
            boolean first = true;
            for (OfflinePlayer player : preselected()) {

                textList = textList.append(nextName);
                if (first) {
                    first = false;
                } else {
                    textList = textList.append(text(", ", NamedTextColor.GRAY));
                }
                nextName = text(player.getName(), NamedTextColor.AQUA);

            }
            textList = textList.append(nextName);
            Bukkit.broadcast(text(preselected().size(), NamedTextColor.AQUA).append(text(" boogies have been preselected: ", NamedTextColor.YELLOW)).append(textList).append(text(".", NamedTextColor.YELLOW)));
        }

        public List<OfflinePlayer> preselected() {
            return preselectedBoogies;
        }

        public void approve() {
            Quipt.INSTANCE.heartbeat().flutter(new BoogeyTimerFlutter(ParticipantManager.this, List.copyOf(preselectedBoogies)));
            preselectedBoogies.clear();
        }

        public void finish(List<OfflinePlayer> selected) {
            for (OfflinePlayer offlinePlayer : selected) {
                boogey(offlinePlayer, true);
            }
        }
    }


}
