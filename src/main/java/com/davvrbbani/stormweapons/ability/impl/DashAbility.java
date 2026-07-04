package com.davvrbbani.stormweapons.ability.impl;

import com.davvrbbani.stormweapons.ability.Ability;
import com.davvrbbani.stormweapons.ability.AbilityContext;
import com.davvrbbani.stormweapons.model.WeaponAbility;
import com.davvrbbani.stormweapons.util.ParticleUtil;
import com.davvrbbani.stormweapons.util.SoundUtil;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.util.Vector;

public final class DashAbility implements Ability {
    @Override
    public String getName() {
        return "DASH";
    }

    @Override
    public void execute(AbilityContext context, WeaponAbility config) {
        Player player = context.getPlayer();
        Location loc = player.getLocation();
        
        double multiplier = config.getMetadataDouble("multiplier", 1.5);
        double verticalBoost = config.getMetadataDouble("vertical-boost", 0.2);

        Vector direction = loc.getDirection().normalize().multiply(multiplier);
        direction.setY(verticalBoost);

        player.setVelocity(direction);

        String particleName = config.getMetadataString("particle", "CLOUD");
        ParticleUtil.spawnParticle(loc.add(0, 0.5, 0), particleName, 15, 0.2, 0.2, 0.2, 0.05);

        String soundName = config.getMetadataString("sound", "ENTITY_WIND_CHARGE_THROW");
        SoundUtil.playSound(loc, soundName, 1.0f, 1.2f);
    }
}
