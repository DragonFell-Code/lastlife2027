package com.dragon.lastlife.sessions;

import com.dragon.lastlife.config.DefaultConfig;
import live.qsmc.quipt.core.QuiptIntegration;
import live.qsmc.quipt.core.config.ConfigTemplate;
import live.qsmc.quipt.core.config.factories.GenericFactory;
import live.qsmc.quipt.core.config.objects.ConfigString;
import live.qsmc.quipt.core.data.registries.Registries;
import live.qsmc.quipt.core.data.registries.Registry;

import java.io.File;
import java.io.IOException;

public class SessionManager {

    QuiptIntegration integration;

    int currentSession = 0;

    Registry<Session> sessionCache = Registries.register("sessions", (k,v) -> null);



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

    public int current() {
        return currentSession;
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
        sessionCache.register(name, session);
        return session;
    }

    public Session get(){
        return get(this.currentSession);
    }

    public Session get(int id) {
        String name = id + "";
        if(sessionCache.get(name).isPresent())
            return sessionCache.get(name).get();
        Session session = (Session) integration.configs().config(name);
        sessionCache.register(name, session);
        return session;
    }
}
