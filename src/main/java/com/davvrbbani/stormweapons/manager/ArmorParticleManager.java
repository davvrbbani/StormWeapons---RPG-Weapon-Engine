package com.davvrbbani.stormweapons.manager;

import com.davvrbbani.stormweapons.StormWeapons;
import com.davvrbbani.stormweapons.model.CustomWeapon;
import com.davvrbbani.stormweapons.util.ParticleUtil;
import com.davvrbbani.stormweapons.util.TriggerHandler;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;
import java.util.Random;

public final class ArmorParticleManager {
    private final StormWeapons plugin;
    private final Random random = new Random();

    public ArmorParticleManager(StormWeapons plugin) {
        this.plugin = plugin;

        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    // Scan armor contents
                    ItemStack[] armorContents = player.getInventory().getArmorContents();
                    if (armorContents == null) continue;

                    for (ItemStack armor : armorContents) {
                        CustomWeapon weapon = TriggerHandler.getCustomWeapon(plugin, armor);
                        if (weapon != null && !weapon.getParticles().isEmpty()) {
                            spawnArmorParticles(player, weapon);
                        }
                    }
                }
            }
        }.runTaskTimer(plugin, 10L, 10L); // Run every 10 ticks (0.5s)
    }

    private void spawnArmorParticles(Player player, CustomWeapon weapon) {
        Location loc = player.getLocation();
        for (String pStr : weapon.getParticles()) {
            // Spawn 3 particles per tick for each piece of armor at random body heights (0.0 to 1.8m)
            for (int i = 0; i < 3; i++) {
                double height = random.nextDouble() * 1.8;
                double angle = random.nextDouble() * 2 * Math.PI;
                double xOffset = Math.cos(angle) * 0.45;
                double zOffset = Math.sin(angle) * 0.45;
                
                Location particleLoc = loc.clone().add(xOffset, height, zOffset);
                ParticleUtil.spawnParticle(
                        particleLoc,
                        pStr,
                        1,
                        0.05, 0.05, 0.05,
                        0.01
                );
            }
        }
    }
}
