package com.davvrbbani.stormweapons.listener;

import com.davvrbbani.stormweapons.StormWeapons;
import com.davvrbbani.stormweapons.factory.ItemFactory;
import com.davvrbbani.stormweapons.model.CustomWeapon;
import com.davvrbbani.stormweapons.model.TrailConfig;
import com.davvrbbani.stormweapons.model.WeaponAbility;
import com.davvrbbani.stormweapons.trigger.TriggerType;
import com.davvrbbani.stormweapons.util.ParticleUtil;
import com.davvrbbani.stormweapons.util.TriggerHandler;
import com.davvrbbani.stormweapons.ability.Ability;
import com.davvrbbani.stormweapons.ability.AbilityContext;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityShootBowEvent;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.scheduler.BukkitRunnable;
import java.util.Map;

public final class BowShootListener implements Listener {
    private final StormWeapons plugin;
    private final NamespacedKey projectileWeaponKey;

    public BowShootListener(StormWeapons plugin) {
        this.plugin = plugin;
        this.projectileWeaponKey = new NamespacedKey(plugin, "proj_weapon_id");
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBowShoot(EntityShootBowEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;

        CustomWeapon weapon = TriggerHandler.getCustomWeapon(plugin, event.getBow());
        if (weapon == null) return;

        // Trigger BOW_SHOOT
        TriggerHandler.handleTrigger(
                plugin,
                player,
                event.getBow(),
                TriggerType.BOW_SHOOT,
                null,
                player.getLocation(),
                event.getProjectile()
        );

        // Tag the projectile so we know which weapon it came from on hit
        Entity proj = event.getProjectile();
        if (proj != null) {
            proj.getPersistentDataContainer().set(
                    projectileWeaponKey,
                    PersistentDataType.STRING,
                    weapon.getId()
            );

            // Apply speed multiplier
            double speedMult = weapon.getProjectileSpeedMultiplier();
            if (speedMult != 1.0) {
                proj.setVelocity(proj.getVelocity().multiply(speedMult));
            }

            // Apply split logic
            int splitAmount = weapon.getProjectileSplitAmount();
            if (splitAmount > 1) {
                org.bukkit.Location shootLoc = player.getEyeLocation();
                org.bukkit.util.Vector velocity = proj.getVelocity();
                double speed = velocity.length();
                org.bukkit.util.Vector direction = velocity.clone().normalize();

                for (int i = 0; i < splitAmount - 1; i++) {
                    org.bukkit.util.Vector spreadDir = direction.clone().add(new org.bukkit.util.Vector(
                        (Math.random() - 0.5) * 0.15,
                        (Math.random() - 0.5) * 0.15,
                        (Math.random() - 0.5) * 0.15
                    )).normalize().multiply(speed);

                    Entity spawned = player.getWorld().spawnEntity(shootLoc, proj.getType());
                    if (spawned instanceof org.bukkit.entity.Projectile newProj) {
                        newProj.setShooter(player);
                        newProj.setVelocity(spreadDir);
                        newProj.getPersistentDataContainer().set(
                                projectileWeaponKey,
                                PersistentDataType.STRING,
                                weapon.getId()
                        );
                    }
                }
            }

            // Handle Flight Trail if configured
            TrailConfig trail = weapon.getTrail();
            if (trail != null) {
                new BukkitRunnable() {
                    int ticks = 0;

                    @Override
                    public void run() {
                        if (proj.isDead() || !proj.isValid() || proj.isOnGround()) {
                            cancel();
                            return;
                        }

                        // Spawn trail particles
                        ParticleUtil.spawnParticle(
                                proj.getLocation(),
                                trail.getParticle(),
                                trail.getDensity(),
                                0.1, 0.1, 0.1,
                                0.01
                        );

                        // Trigger periodic trail sub-ability (e.g. lightning visual trail)
                        if (trail.hasAbility() && ticks % trail.getAbilityIntervalTicks() == 0) {
                            Ability ab = plugin.getAbilityRegistry().get(trail.getAbility());
                            if (ab != null) {
                                WeaponAbility trailAb = new WeaponAbility(
                                        TriggerType.BOW_SHOOT,
                                        trail.getAbility(),
                                        0, 100, 0, 0, null,
                                        Map.of("particle", "ELECTRIC_SPARK", "sound", "ENTITY_LIGHTNING_BOLT_THUNDER")
                                );
                                AbilityContext context = new AbilityContext.Builder(player, weapon, TriggerType.BOW_SHOOT)
                                        .targetLocation(proj.getLocation())
                                        .projectile(proj)
                                        .build();
                                ab.execute(context, trailAb);
                            }
                        }

                        ticks++;
                    }
                }.runTaskTimer(plugin, 1L, 1L); // Run every 1 tick
            }
        }
    }
}
