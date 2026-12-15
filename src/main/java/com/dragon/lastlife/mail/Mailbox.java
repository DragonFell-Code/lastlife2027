package com.dragon.lastlife.mail;

import live.qsmc.quipt.core.config.ConfigTemplate;
import live.qsmc.quipt.core.data.JsonSerializable;
import live.qsmc.quipt.minecraft.events.party.Party;
import live.qsmc.quipt.paper.QuiptPaper;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.ArmorStand;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Shulker;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.json.JSONObject;

import java.util.UUID;

public class Mailbox implements JsonSerializable {

    public ArmorStand armorStand;
    public Shulker shulker;
    public Inventory inventory;
    public Party party;

    protected Mailbox(Party party, ArmorStand armorStand, Shulker shulker) {
        this.armorStand = armorStand;
        this.shulker = shulker;
        this.inventory = Bukkit.createInventory(null, InventoryType.CHEST, Component.text(party.id() + " Team Mailbox"));
    }

    protected Mailbox(JSONObject json) {
        if(!json.has("party"))
            throw new IllegalArgumentException("Invalid JSON for Mailbox. Requires ['party']");
        party = QuiptPaper.instance().parties().get(json.getString("party"));
        if(party == null)
            throw new IllegalArgumentException("Invalid JSON for Mailbox. Party does not exist.");
        this.inventory = Bukkit.createInventory(null, InventoryType.CHEST, Component.text(party.id() + " Team Mailbox"));
        fromJson(json);
    }

    public Location location(){
        return shulker.getLocation();
    }

    public Party party(){
        return party;
    }


    @Override
    public void fromJson(JSONObject json) {
        if (!json.has("armorStand") || !json.has("shulker"))
            throw new IllegalArgumentException("Invalid JSON for Mailbox. Requires ['armorStand', 'shulker']");
        if (!(json.get("armorStand") instanceof String))
            throw new IllegalArgumentException("Invalid JSON for Mailbox. 'armorStand' must be a entity UUID in String format.");
        if (!(json.get("shulker") instanceof String))
            throw new IllegalArgumentException("Invalid JSON for Mailbox. 'shulker' must be a entity UUID in String format.");
        if(party == null){
            if(!json.has("party"))
                throw new IllegalArgumentException("Invalid JSON for Mailbox. Requires ['party']");
            party = QuiptPaper.instance().parties().get(json.getString("party"));
            if(party == null)
                throw new IllegalArgumentException("Invalid JSON for Mailbox. Party does not exist.");
        }
        Entity preArmorStand = Bukkit.getEntity(UUID.fromString(json.getString("armorStand")));
        if (!(preArmorStand instanceof ArmorStand armorStand))
            throw new IllegalStateException("Invalid Entity. 'armorStand' exists but must be a ArmorStand entity.");
        this.armorStand = armorStand;
        Entity preShulker = Bukkit.getEntity(UUID.fromString(json.getString("shulker")));
        if (!(preShulker instanceof Shulker shulker))
            throw new IllegalStateException("Invalid Entity. 'shulker' exists but must be a Shulker entity.");
        this.shulker = shulker;
        if(json.has("inventory")){
            JSONObject invJson = json.getJSONObject("inventory");
            for(String key : invJson.keySet()){
                ItemStack item = Bukkit.getItemFactory().createItemStack(invJson.getString(key));
                int slot = Integer.parseInt(key);
                inventory.setItem(slot, item);
            }
        }
    }

    @Override
    public JSONObject json() {
        JSONObject json = new JSONObject();
        json.put("armorStand", armorStand.getUniqueId().toString());
        json.put("shulker", shulker.getUniqueId().toString());
        JSONObject invJson = new JSONObject();
        for(int i = 0; i < inventory.getSize(); i++){
            ItemStack item = inventory.getItem(i);
            invJson.put(String.valueOf(i), item != null ? stringify(item) : "minecraft:air");
        }
        json.put("inventory", invJson);
        return json;
    }

    protected void drop() {
        ItemStack mailbox = armorStand.getEquipment().getHelmet().asOne();
        Location location = shulker.getLocation();
        armorStand.remove();
        shulker.remove();
        location.getWorld().dropItem(location, mailbox);
    }

    public Inventory inventory() {
        return inventory;
    }

    private String stringify(ItemStack item) {
        String id = item.getType().getKey().toString();
        if (item.hasItemMeta()) {
            // Returns components in "[key=value,...]" format (e.g., "[minecraft:custom_name='\"Excalibur\"']")
            return id + item.getItemMeta().getAsComponentString();
        }
        return id;
    }

}
