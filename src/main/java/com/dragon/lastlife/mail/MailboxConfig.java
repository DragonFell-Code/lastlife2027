package com.dragon.lastlife.mail;

import live.qsmc.quipt.core.QuiptIntegration;
import live.qsmc.quipt.core.config.Config;
import live.qsmc.quipt.core.config.ConfigTemplate;
import live.qsmc.quipt.core.config.ConfigValue;
import live.qsmc.quipt.core.config.objects.ConfigMap;
import org.json.JSONObject;

import java.io.File;
import java.lang.reflect.Field;

@ConfigTemplate(name = "mailboxes", ext = ConfigTemplate.Extension.JSON)
public class MailboxConfig extends Config {

    @ConfigValue
    JSONObject data = new JSONObject();

    public MailboxConfig(File file, String name, ConfigTemplate.Extension extension, QuiptIntegration integration) {
        super(file, name, extension, integration);
    }


    @Override
    public void update(Field field, int i) {

    }
}
