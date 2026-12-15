package com.dragon.lastlife.sessions;

import live.qsmc.quipt.core.QuiptIntegration;
import live.qsmc.quipt.core.config.Config;
import live.qsmc.quipt.core.config.ConfigTemplate;
import live.qsmc.quipt.core.config.ConfigValue;
import live.qsmc.quipt.core.config.objects.ConfigMap;
import live.qsmc.quipt.core.config.objects.ConfigObject;
import org.bukkit.event.entity.PlayerDeathEvent;

import java.io.File;
import java.lang.reflect.Field;

public class Session extends Config {

    @ConfigValue
    public ConfigMap<Death> deaths;


    public Session(File file, String name, ConfigTemplate.Extension extension, QuiptIntegration integration) {
        super(file, name, extension, integration);
        deaths = new ConfigMap<>(integration);
    }

    @Override
    public void update(Field field, int i) {

    }

    public void death(PlayerDeathEvent e){
        Death death = new Death(integration());
        death.id = e.getPlayer().getUniqueId() + "-" + System.currentTimeMillis();
        death.player = e.getPlayer().getName();
        death.message = e.getDeathMessage();
        death.type = e.getDamageSource().getDamageType().getKey().asString();
        death.entity = e.getDamageSource().getCausingEntity() != null ? e.getDamageSource().getCausingEntity().getName() : "Unknown/None";
        death.time = System.currentTimeMillis();
        deaths.put(death);
        save();
    }



    public static class Death extends ConfigObject {

        public String player;
        public String message;
        public long time;
        public String type;
        public String entity;

        public Death(QuiptIntegration integration) {
            super(integration);
        }
    }




}
