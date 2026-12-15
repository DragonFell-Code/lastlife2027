package com.dragon.lastlife.listeners;

import com.dragon.lastlife.LastLife;
import com.dragon.lastlife.config.DefaultConfig;
import com.dragon.lastlife.mail.Mailbox;
import com.dragon.lastlife.mail.Mailboxes;
import com.dragon.lastlife.bot.LastLifeBot;
import com.dragon.lastlife.participants.ParticipantManager;
import com.dragon.lastlife.sessions.SessionManager;
import io.papermc.paper.event.player.PrePlayerAttackEntityEvent;
import live.qsmc.quipt.core.discord.embed.Embed;
import live.qsmc.quipt.minecraft.events.party.Party;
import live.qsmc.quipt.minecraft.utils.chat.MessageUtils;
import live.qsmc.quipt.paper.QuiptPaper;
import live.qsmc.quipt.paper.QuiptPlugin;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextReplacementConfig;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Shulker;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.plugin.java.JavaPlugin;

import java.awt.*;
import java.util.UUID;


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
    public void onPlayerAttack(PrePlayerAttackEntityEvent event){
        if(event.getAttacked().getPersistentDataContainer().has(new NamespacedKey("lastlife", "mailbox"))){
            event.setCancelled(true);
            if(event.getAttacked() instanceof ArmorStand stand){
                if(stand.getPersistentDataContainer().has(new NamespacedKey("lastlife", "mailbox_shulker"), PersistentDataType.STRING)){
                    String shulkerId = stand.getPersistentDataContainer().get(new NamespacedKey("lastlife", "mailbox_shulker"), PersistentDataType.STRING);
                    Shulker shulker = (Shulker) Bukkit.getEntity(UUID.fromString(shulkerId));
                    dropMailbox(shulker);
                }
            }
            if(event.getAttacked() instanceof Shulker shulker){
                dropMailbox(shulker);
            }
        }


    }

    private void dropMailbox(Shulker shulker){
        if(shulker != null){
            Mailbox mailbox = Mailboxes.get(shulker.getLocation());
            if(mailbox != null){
                Mailboxes.drop(mailbox);
            }
        }
    }
    @EventHandler
    public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
        Entity entity = event.getRightClicked();
        if(entity.getPersistentDataContainer().has(new NamespacedKey("lastlife", "mailbox"))){
            event.setCancelled(true);
            if(entity instanceof ArmorStand stand){
                if(stand.getPersistentDataContainer().has(new NamespacedKey("lastlife", "mailbox_shulker"), PersistentDataType.STRING)){
                    String shulkerId = stand.getPersistentDataContainer().get(new NamespacedKey("lastlife", "mailbox_shulker"), PersistentDataType.STRING);
                    Shulker shulker = (Shulker) Bukkit.getEntity(UUID.fromString(shulkerId));
                    openMailbox(event.getPlayer(), shulker);
                }
            }
            if(entity instanceof Shulker shulker){
                openMailbox(event.getPlayer(), shulker);
            }
        }
    }

    private void openMailbox(Player player, Shulker shulker){
        if(shulker != null){
            Mailbox mailbox = Mailboxes.get(shulker.getLocation());
            if(mailbox != null){
                player.openInventory(mailbox.inventory());
            }
        }
    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {
        //todo Make sure player is not in labyrinth
        ItemStack held = event.getPlayer().getEquipment().getItemInMainHand();
        if (event.getClickedBlock() != null) {
            if (!held.hasItemMeta()) return;
            ItemMeta meta = held.getItemMeta();
            if(meta.hasItemModel()){
                NamespacedKey model = meta.getItemModel();
                assert model != null;
                if(model.getNamespace().equalsIgnoreCase("lastlife") && model.getKey().contains("mailbox_")){
                    event.setCancelled(true);
                    if(Mailboxes.contains(event.getClickedBlock().getLocation().clone().add(0,1,0)))
                        return;


                    QuiptPaper quipt = QuiptPaper.instance();
                    Party party = quipt.parties().get(quipt.players().of(event.getPlayer())).orElseThrow();

                    Mailbox mailbox = Mailboxes.create(party, event.getClickedBlock().getLocation().clone(), held);
                    event.getPlayer().getEquipment().setItemInMainHand(held.clone().subtract(1));
                }
            }
        }
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        //Initialize players. If player has joined before, this just loads their data. If the player hasn't been registered before, it sets default values.
        Player player = event.getPlayer();
        manager().initialize(player);
        event.getPlayer().sendMessage(MessageUtils.get("lastlife.welcome", LastLife.instance().sessions().current()));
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
        SessionManager sessions = LastLife.instance().sessions();
        DefaultConfig config = LastLife.instance().integration().configs().config(DefaultConfig.class);
        if(sessions.current() != 0 && config.status.equals(LastLife.Status.DURING)){
            sessions.get().death(e);
        }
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
        if (lives <= 0) {
            e.setCancelled(true);
            e.getPlayer().setHealth(e.getPlayer().getHealthScale());
            e.getPlayer().setGameMode(GameMode.SPECTATOR);
            e.getPlayer().getWorld().strikeLightningEffect(e.getPlayer().getLocation());
            for (Player p : Bukkit.getOnlinePlayers()) {
                p.playSound(p.getLocation(), Sound.ENTITY_LIGHTNING_BOLT_THUNDER, 1.0f, 1.0f);
                p.sendMessage(Component.text(e.getPlayer().getName() + " has been eliminated.", NamedTextColor.RED));
            }
        }
    }
}
