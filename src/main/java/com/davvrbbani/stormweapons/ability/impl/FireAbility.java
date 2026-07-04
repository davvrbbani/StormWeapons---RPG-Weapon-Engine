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

public final class FireAbility implements Ability {
    @Override
    public String getName() {
        return "FIRE";
    }

    @Override
    public void execute(AbilityContext context, WeaponAbility config) {
        Player player = context.getPlayer();
        Entity targetEnt = context.getTargetEntity();
        Location targetLoc = null;

        int durationSeconds = config.getMetadataInt("duration", 5);
        int fireTicks = durationSeconds * 20;

        if (targetEnt != null) {
            targetLoc = targetEnt.getLocation();
            targetEnt.setFireTicks(fireTicks);
            if (config.getDamage() > 0 && targetEnt instanceof Damageable damageable) {
                damageable.damage(config.getDamage(), player);
            }
        } else if (context.getTargetLocation() != null) {
            targetLoc = context.getTargetLocation();
        } else {
            double maxRange = config.getMetadataDouble("range", 15.0);
            RayTraceResult rayTrace = player.getWorld().rayTraceEntities(
                    player.getEyeLocation(),
                    player.getLocation().getDirection(),
                    maxRange,
                    entity -> entity != player
            );
            if (rayTrace != null && rayTrace.getHitEntity() != null) {
                targetEnt = rayTrace.getHitEntity();
                targetLoc = targetEnt.getLocation();
                targetEnt.setFireTicks(fireTicks);
                if (config.getDamage() > 0 && targetEnt instanceof Damageable damageable) {
                    damageable.damage(config.getDamage(), player);
                }
            } else {
                RayTraceResult blockTrace = player.getWorld().rayTraceBlocks(
                        player.getEyeLocation(),
                        player.getLocation().getDirection(),
                        maxRange
                );
                if (blockTrace != null && blockTrace.getHitBlock() != null) {
                    targetLoc = blockTrace.getHitBlock().getLocation().add(0.5, 1.0, 0.5);
                } else {
                    targetLoc = player.getEyeLocation().add(player.getLocation().getDirection().multiply(4.0));
                }
            }
        }

        World world = targetLoc.getWorld();
        if (world == null) return;

        // Visual and Sound effects
        String particleName = config.getMetadataString("particle", "FLAME");
        ParticleUtil.spawnParticle(targetLoc, particleName, 25, 0.3, 0.3, 0.3, 0.05);

        String soundName = config.getMetadataString("sound", "ITEM_FIRECHARGE_USE");
        SoundUtil.playSound(targetLoc, soundName, 1.0f, 1.0f);

        // Splash ignition if radius > 0
        double radius = config.getRadius();
        double damage = config.getDamage();
        if (radius > 0) {
            for (Entity entity : world.getNearbyEntities(targetLoc, radius, radius, radius)) {
                if (entity == player || entity == targetEnt) continue;
                entity.setFireTicks(fireTicks);
                if (damage > 0 && entity instanceof Damageable damageable) {
                    damageable.damage(damage, player);
                }
            }
        }
    }
}
