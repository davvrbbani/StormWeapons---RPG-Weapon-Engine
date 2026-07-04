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
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.RayTraceResult;

public final class FreezeAbility implements Ability {
    @Override
    public String getName() {
        return "FREEZE";
    }

    @Override
    public void execute(AbilityContext context, WeaponAbility config) {
        Player player = context.getPlayer();
        Entity targetEnt = context.getTargetEntity();
        Location targetLoc = null;

        int durationSeconds = config.getMetadataInt("duration", 4);
        int ticks = durationSeconds * 20;
        int amplifier = config.getMetadataInt("amplifier", 2); // default Slowness III

        if (targetEnt != null) {
            targetLoc = targetEnt.getLocation();
            freezeEntity(targetEnt, ticks, amplifier, config.getDamage(), player);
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
                freezeEntity(targetEnt, ticks, amplifier, config.getDamage(), player);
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

        // Effects
        String particleName = config.getMetadataString("particle", "SNOWFLAKE");
        ParticleUtil.spawnParticle(targetLoc, particleName, 30, 0.4, 0.4, 0.4, 0.02);

        String soundName = config.getMetadataString("sound", "BLOCK_GLASS_BREAK");
        SoundUtil.playSound(targetLoc, soundName, 1.0f, 1.5f);

        // Splash freezing if radius > 0
        double radius = config.getRadius();
        double damage = config.getDamage();
        if (radius > 0) {
            for (Entity entity : world.getNearbyEntities(targetLoc, radius, radius, radius)) {
                if (entity == player || entity == targetEnt) continue;
                freezeEntity(entity, ticks, amplifier, damage, player);
            }
        }
    }

    private void freezeEntity(Entity entity, int ticks, int amplifier, double damage, Player source) {
        entity.setFreezeTicks(ticks);
        if (entity instanceof LivingEntity living) {
            living.addPotionEffect(new PotionEffect(PotionEffectType.SLOWNESS, ticks, amplifier));
            if (damage > 0) {
                living.damage(damage, source);
            }
        }
    }
}
