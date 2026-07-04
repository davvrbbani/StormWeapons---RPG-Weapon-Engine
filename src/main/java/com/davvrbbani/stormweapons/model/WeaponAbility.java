package com.davvrbbani.stormweapons.model;

import com.davvrbbani.stormweapons.trigger.TriggerType;
import java.util.Collections;
import java.util.Map;

public final class WeaponAbility {
    private final TriggerType trigger;
    private final String abilityName;
    private final double cooldown;
    private final double chance;
    private final double radius;
    private final double damage;
    private final String permission;
    private final Map<String, Object> metadata;

    public WeaponAbility(TriggerType trigger, String abilityName, double cooldown, double chance,
                         double radius, double damage, String permission, Map<String, Object> metadata) {
        this.trigger = trigger;
        this.abilityName = abilityName.toUpperCase();
        this.cooldown = cooldown;
        this.chance = chance;
        this.radius = radius;
        this.damage = damage;
        this.permission = permission;
        this.metadata = metadata != null ? Map.copyOf(metadata) : Collections.emptyMap();
    }

    public TriggerType getTrigger() {
        return trigger;
    }

    public String getAbilityName() {
        return abilityName;
    }

    public double getCooldown() {
        return cooldown;
    }

    public double getChance() {
        return chance;
    }

    public double getRadius() {
        return radius;
    }

    public double getDamage() {
        return damage;
    }

    public String getPermission() {
        return permission;
    }

    public Map<String, Object> getMetadata() {
        return metadata;
    }

    public Object getMetadataValue(String key) {
        return metadata.get(key);
    }

    public String getMetadataString(String key, String def) {
        Object val = metadata.get(key);
        return val != null ? val.toString() : def;
    }

    public int getMetadataInt(String key, int def) {
        Object val = metadata.get(key);
        if (val instanceof Number num) {
            return num.intValue();
        }
        if (val instanceof String str) {
            try {
                return Integer.parseInt(str);
            } catch (NumberFormatException ignored) {}
        }
        return def;
    }

    public double getMetadataDouble(String key, double def) {
        Object val = metadata.get(key);
        if (val instanceof Number num) {
            return num.doubleValue();
        }
        if (val instanceof String str) {
            try {
                return Double.parseDouble(str);
            } catch (NumberFormatException ignored) {}
        }
        return def;
    }

    public boolean getMetadataBoolean(String key, boolean def) {
        Object val = metadata.get(key);
        if (val instanceof Boolean b) {
            return b;
        }
        if (val instanceof String str) {
            return Boolean.parseBoolean(str);
        }
        return def;
    }
}
