package com.dragon.charity;

import live.qsmc.quipt.core.QuiptIntegration;
import live.qsmc.quipt.core.config.objects.ConfigObject;
import live.qsmc.quipt.core.data.JsonSerializable;

import java.util.UUID;

public class Participant implements JsonSerializable {
    UUID uuid;
    int lives;
    String team;

    
}
