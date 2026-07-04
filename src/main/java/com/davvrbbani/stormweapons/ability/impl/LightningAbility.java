package com.davvrbbani.stormweapons.ability.impl;

import com.davvrbbani.stormweapons.ability.Ability;
import com.davvrbbani.stormweapons.ability.AbilityContext;
import com.davvrbbani.stormweapons.model.WeaponAbility;
import com.davvrbbani.stormweapons.util.ParticleUtil;
import com.davvrbbani.stormweapons.util.SoundUtil;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Damageable;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.util.RayTraceResult;

public final class LightningAbility implements Ability {
    @Override
    public String getName() {
        return "LIGHTNING";
    }

    @Override
    public void execute(AbilityContext context, WeaponAbility config) {
        Player player = context.getPlayer();
        Location targetLoc = null;

        // 1. Resolve Target Location
        if (context.getTargetEntity() != null) {
            targetLoc = context.getTargetEntity().getLocation();
        } else if (context.getTargetLocation() != null) {
            targetLoc = context.getTargetLocation();
        } else {
            // Raytrace block target
            double maxRange = config.getMetadataDouble("range", 20.0);
            RayTraceResult rayTrace = player.getWorld().rayTraceBlocks(
                    player.getEyeLocation(),
                    player.getLocation().getDirection(),
                    maxRange
            );
            if (rayTrace != null && rayTrace.getHitBlock() != null) {
                targetLoc = rayTrace.getHitBlock().getLocation().add(0.5, 1.0, 0.5);
            } else {
                targetLoc = player.getEyeLocation().add(player.getLocation().getDirection().multiply(5.0));
            }
        }

        World world = targetLoc.getWorld();
        if (world == null) return;

        // 2. Play Effects
        world.strikeLightningEffect(targetLoc);
        
        String particleName = config.getMetadataString("particle", "ELECTRIC_SPARK");
        ParticleUtil.spawnParticle(targetLoc, particleName, 20, 0.5, 0.5, 0.5, 0.1);

        String soundName = config.getMetadataString("sound", "ENTITY_LIGHTNING_BOLT_THUNDER");
        SoundUtil.playSound(targetLoc, soundName, 1.0f, 1.0f);

        // 3. Deal Damage
        double damage = config.getDamage();
        double radius = config.getRadius();

        if (damage > 0 && radius > 0) {
            for (Entity entity : world.getNearbyEntities(targetLoc, radius, radius, radius)) {
                if (entity == player) continue;
                if (entity instanceof Damageable damageable) {
                    damageable.damage(damage, player);
                }
            }
        }
    }
}
