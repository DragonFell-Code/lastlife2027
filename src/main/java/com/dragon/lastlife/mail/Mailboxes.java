package com.dragon.lastlife.mail;

import live.qsmc.quipt.core.QuiptIntegration;
import live.qsmc.quipt.core.config.ConfigManager;
import live.qsmc.quipt.core.data.registries.Registries;
import live.qsmc.quipt.core.data.registries.Registry;
import live.qsmc.quipt.minecraft.events.party.Party;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Shulker;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;
import org.jetbrains.annotations.NotNull;
import org.json.JSONObject;

import java.util.Objects;

public class Mailboxes {

    private static Registry<Mailbox> mailboxes;
    private static MailboxConfig config;

    private static QuiptIntegration integration;

    private Mailboxes() {
        throw new RuntimeException("Utility Class");
    }

    public static void init(QuiptIntegration integration) {
        Mailboxes.integration = integration;
        mailboxes = Registries.register("mailboxes", (key, value) -> new Mailbox(value));
        config = integration.configs().register(MailboxConfig.class);

        load();
    }

    public static void reload() {
        mailboxes.clear();
        config = integration.configs().config(MailboxConfig.class);
        load();
    }

    public static void load() {
        JSONObject data = config.data;
        for (String key : data.keySet()) {
            mailboxes.register(key, new Mailbox(data.getJSONObject(key)));
        }
    }

    public static void save() {
        JSONObject data = new JSONObject();
        for (String key : mailboxes.keys()) {
            Mailbox mailbox = mailboxes.get(key).orElseThrow();
            data.put(key, mailbox.json());
        }
        config.data = data;
        config.save();
    }

    public static Mailbox create(Party party, @NotNull Location location, ItemStack held) {
        Shulker shulker = location.getWorld().spawn(location.clone().add(0, 1.2, 0), Shulker.class);
        shulker.setInvisible(true);
        shulker.setGravity(false);
        shulker.setInvulnerable(true);
        shulker.setAI(false);
        if (shulker.getAttribute(Attribute.SCALE) != null)
            Objects.requireNonNull(shulker.getAttribute(Attribute.SCALE)).setBaseValue(0.95);

        ArmorStand armorStand = location.getWorld().spawn(location.clone().add(0.5, -1.2, 0.5), ArmorStand.class);
        armorStand.getEquipment().setHelmet(held);
        armorStand.setGravity(false);
        armorStand.setInvulnerable(true);
        armorStand.setInvisible(true);
        if (armorStand.getAttribute(Attribute.SCALE) != null)
            Objects.requireNonNull(armorStand.getAttribute(Attribute.SCALE)).setBaseValue(1.6);
        Mailbox mailbox = new Mailbox(party, armorStand, shulker);
        mailboxes.register(party.id + "_mailbox", mailbox);

        armorStand.getPersistentDataContainer().set(new NamespacedKey("lastlife", "mailbox"), PersistentDataType.STRING, shulker.getUniqueId().toString());
        shulker.getPersistentDataContainer().set(new NamespacedKey("lastlife", "mailbox"), PersistentDataType.STRING, armorStand.getUniqueId().toString());
        save();
        return mailbox;
    }

    public static boolean contains(@NotNull Location location) {
        for (String key : mailboxes.keys()) {
            Mailbox mailbox = mailboxes.get(key).orElseThrow();
            if (mailbox.location().distance(location) <= 2)
                return true;
        }
        return false;
    }

    public static void drop(@NotNull Mailbox mailbox) {
        mailbox.drop();
        mailboxes.remove(mailbox.party().id() + "_mailbox");
        save();
    }


    public static Mailbox get(@NotNull Location location) {
        for (String key : mailboxes.keys()) {
            Mailbox mailbox = mailboxes.get(key).orElseThrow();
            if (mailbox.location().distance(location) <= 1)
                return mailbox;
        }
        return null;
    }
}
