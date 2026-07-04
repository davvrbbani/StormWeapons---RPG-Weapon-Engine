package com.davvrbbani.stormweapons.ability;

import com.davvrbbani.stormweapons.model.CustomWeapon;
import com.davvrbbani.stormweapons.trigger.TriggerType;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

public final class AbilityContext {
    private final Player player;
    private final Entity targetEntity;
    private final Entity projectile;
    private final Location targetLocation;
    private final TriggerType triggerType;
    private final CustomWeapon weapon;
    private final Map<String, Object> properties;

    private AbilityContext(Builder builder) {
        this.player = builder.player;
        this.targetEntity = builder.targetEntity;
        this.projectile = builder.projectile;
        this.targetLocation = builder.targetLocation;
        this.triggerType = builder.triggerType;
        this.weapon = builder.weapon;
        this.properties = Map.copyOf(builder.properties);
    }

    public Player getPlayer() {
        return player;
    }

    public Entity getTargetEntity() {
        return targetEntity;
    }

    public Entity getProjectile() {
        return projectile;
    }

    public Location getTargetLocation() {
        return targetLocation;
    }

    public TriggerType getTriggerType() {
        return triggerType;
    }

    public CustomWeapon getWeapon() {
        return weapon;
    }

    public Map<String, Object> getProperties() {
        return properties;
    }

    public Object getProperty(String key) {
        return properties.get(key);
    }

    @SuppressWarnings("unchecked")
    public <T> T getProperty(String key, Class<T> clazz) {
        Object val = properties.get(key);
        if (val != null && clazz.isAssignableFrom(val.getClass())) {
            return (T) val;
        }
        return null;
    }

    public static class Builder {
        private final Player player;
        private final CustomWeapon weapon;
        private final TriggerType triggerType;
        private Entity targetEntity;
        private Entity projectile;
        private Location targetLocation;
        private final Map<String, Object> properties = new HashMap<>();

        public Builder(Player player, CustomWeapon weapon, TriggerType triggerType) {
            this.player = player;
            this.weapon = weapon;
            this.triggerType = triggerType;
        }

        public Builder targetEntity(Entity targetEntity) {
            this.targetEntity = targetEntity;
            return this;
        }

        public Builder projectile(Entity projectile) {
            this.projectile = projectile;
            return this;
        }

        public Builder targetLocation(Location targetLocation) {
            this.targetLocation = targetLocation;
            return this;
        }


        public Builder property(String key, Object value) {
            if (value != null) {
                this.properties.put(key, value);
            }
            return this;
        }

        public AbilityContext build() {
            if (player == null || weapon == null || triggerType == null) {
                throw new IllegalStateException("Player, weapon, and triggerType are required to construct AbilityContext");
            }
            return new AbilityContext(this);
        }
    }
}
