package com.davvrbbani.stormweapons.model;

import org.bukkit.potion.PotionEffectType;

public final class PassiveEffect {
    private final PotionEffectType type;
    private final int amplifier;

    public PassiveEffect(PotionEffectType type, int amplifier) {
        this.type = type;
        this.amplifier = amplifier;
    }

    public PotionEffectType getType() {
        return type;
    }

    public int getAmplifier() {
        return amplifier;
    }
}
