package com.dragon.lastlife.config;

import com.dragon.lastlife.LastLife;
import live.qsmc.quipt.core.QuiptIntegration;
import live.qsmc.quipt.core.config.Config;
import live.qsmc.quipt.core.config.ConfigTemplate;
import live.qsmc.quipt.core.config.ConfigValue;
import live.qsmc.quipt.core.config.objects.ConfigMap;
import live.qsmc.quipt.core.config.objects.ConfigObject;
import live.qsmc.quipt.core.config.objects.ConfigString;
import org.json.JSONObject;

import java.io.File;
import java.lang.reflect.Field;

@ConfigTemplate(name = "config", ext = ConfigTemplate.Extension.JSON)
public class DefaultConfig extends Config {


    @ConfigValue
    public boolean debug_mode = true;

    @ConfigValue
    public String staff_role_name = "Admin";

    @ConfigValue
    public LastLife.Status status = LastLife.Status.BEFORE;

    @ConfigValue
    public long last_boogey_roll = 0;

    @ConfigValue
    public int boogey_timer_minutes = 60;

    @ConfigValue
    public int boogey_delay_minutes = 15;

    @ConfigValue
    public ConfigMap<ConfigString> sessions;

    public DefaultConfig(File file, String name, ConfigTemplate.Extension extension, QuiptIntegration integration) {
        super(file, name, extension, integration);
        sessions = new ConfigMap<>(integration);
    }

    @Override
    public void update(Field field, int i) {

    }

}
