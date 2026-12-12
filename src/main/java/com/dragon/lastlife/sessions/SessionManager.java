package com.dragon.lastlife.sessions;

import com.dragon.lastlife.config.DefaultConfig;
import live.qsmc.quipt.core.QuiptIntegration;
import live.qsmc.quipt.core.config.ConfigTemplate;
import live.qsmc.quipt.core.config.factories.GenericFactory;
import live.qsmc.quipt.core.config.objects.ConfigString;

import java.io.File;
import java.io.IOException;

public class SessionManager {

    QuiptIntegration integration;

    int currentSession = 0;


    public SessionManager(QuiptIntegration integration) throws IOException {
        this.integration = integration;
        integration.configs().factory(new GenericFactory<>(Session.Death.class));
        DefaultConfig config = integration.configs().config(DefaultConfig.class);
        for (ConfigString str : config.sessions.values()) {
            String name = str.value();
            int id = Integer.parseInt(name);
            if(id > currentSession)
                currentSession = id;
            File file = integration.configs().file(name, ConfigTemplate.Extension.JSON);
            Session sessionConfig = new Session(file, name, ConfigTemplate.Extension.JSON, integration);
            integration.configs().register(sessionConfig);
        }
    }

    public Session create() throws IOException {
        DefaultConfig config = integration.configs().config(DefaultConfig.class);
        String name = (1 + config.sessions.size()) + "";
        ConfigTemplate.Extension ext = ConfigTemplate.Extension.JSON;
        File file = integration.configs().file(name, ext);
        Session session = new Session(file, name, ext, integration);
        integration.configs().register(session);
        this.currentSession = config.sessions.size()+1;
        config.sessions.put(new ConfigString(integration, name, name));
        config.save();
        return session;
    }

    public Session get(){
        return get(this.currentSession);
    }

    public Session get(int id) {
        ConfigTemplate.Extension ext = ConfigTemplate.Extension.JSON;
        String name = id + "";
        File file = null;
        try {
            file = integration.configs().file(name, ext);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        return new Session(file, name, ext, integration);
    }
}
