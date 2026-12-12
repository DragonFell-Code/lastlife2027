package com.dragon.lastlife.participants;

import live.qsmc.quipt.core.heartbeat.flutter.Flutter;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.concurrent.TimeUnit;

import static net.kyori.adventure.text.Component.text;

public class BoogeyTimerFlutter implements Flutter {

    private static final int TOTAL_PHASES = 4;                              //A
    private static final int SECONDS_PER_PHASE = 2;                         //B
    private static final int TICKS_PER_PHASE = 20*SECONDS_PER_PHASE;        //C
    private static final int STAY_TICKS = (int) (TICKS_PER_PHASE*0.4);      //D
    private static final int FADE_TICKS = (TICKS_PER_PHASE-STAY_TICKS)/2;   //E

    private final ParticipantManager manager;
    private final List<OfflinePlayer> selected;

    private long last = 0;
    private int remaining = TOTAL_PHASES;

    public BoogeyTimerFlutter(ParticipantManager manager, List<OfflinePlayer> selected) {
        this.manager = manager;
        this.selected = selected;
        last = System.currentTimeMillis();
        broadcast(text("Boogeyman selected in...", NamedTextColor.RED), false);
        for (Player player : Bukkit.getOnlinePlayers()) {

            player.playSound(player.getLocation(), Sound.AMBIENT_CAVE, 1, 1);
        }
    }

    /*
    5* : Boogeyman selected in...
    4- : 3...
    3- : 2...
    2- : 1...
    1- : You are...
    0  : Not the Boogeyman!|The Boogeyman!
     */

    @Override
    public boolean run() {
        long now = System.currentTimeMillis();
        if (now >= last + TimeUnit.MILLISECONDS.convert(SECONDS_PER_PHASE, TimeUnit.SECONDS)) {
            last = now;
            if (remaining > 1) {
                broadcast(text(remaining-1, NamedTextColor.RED).append(text("...")));
            } else {
                if (remaining == 1)
                    broadcast(text("You are...", NamedTextColor.YELLOW));
                else {
                    manager.boogies().finish(selected);
                    Component boogey = text("The Boogeyman!", NamedTextColor.RED);
                    Component safe = text("NOT The Boogeyman!", NamedTextColor.GREEN);
                    for (Player player : Bukkit.getOnlinePlayers()) {
                        boolean boogeyBool = selected.contains(player);
                        player.showTitle(Title.title(Component.empty(), boogeyBool ? boogey : safe, FADE_TICKS, STAY_TICKS, FADE_TICKS));
                        player.playSound(player.getLocation(), boogeyBool ? Sound.ENTITY_ZOMBIE_VILLAGER_CURE : Sound.ITEM_GOAT_HORN_SOUND_0, 1, boogeyBool ? 1 : 2);
                    }
                    return false;
                }
            }
            remaining = remaining - 1;

        }
        return true;
    }

    public void broadcast(Component component){
        broadcast(component, true);
    }

    public void broadcast(Component component, boolean sound) {
        for (Player player : Bukkit.getOnlinePlayers()) {
            player.showTitle(Title.title(Component.empty(), component, FADE_TICKS, STAY_TICKS, FADE_TICKS));
            if (sound)
                player.playSound(player.getLocation(), remaining == 1 ? Sound.BLOCK_NOTE_BLOCK_DIDGERIDOO : Sound.BLOCK_NOTE_BLOCK_DIDGERIDOO, 1, (((float)TOTAL_PHASES+2)-((float)remaining))/((float)TOTAL_PHASES));
        }
    }
}
