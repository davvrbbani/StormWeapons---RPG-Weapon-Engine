package com.davvrbbani.stormweapons.manager;

import com.davvrbbani.stormweapons.StormWeapons;
import com.davvrbbani.stormweapons.model.CustomWeapon;
import com.davvrbbani.stormweapons.model.PassiveEffect;
import com.davvrbbani.stormweapons.util.TriggerHandler;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerItemHeldEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.scheduler.BukkitRunnable;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class PassiveEffectManager implements Listener {
    private final StormWeapons plugin;
    private final Set<UUID> playersWithPassives = new HashSet<>();

    public PassiveEffectManager(StormWeapons plugin) {
        this.plugin = plugin;
        
        // Start a ticking task to apply/refresh effects and handle edge cases
        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    updatePlayerPassives(player);
                }
            }
        }.runTaskTimer(plugin, 20L, 20L); // Run every 20 ticks (1 second)
    }

    private void updatePlayerPassives(Player player) {
        java.util.List<CustomWeapon> activeWeapons = new java.util.ArrayList<>();
        
        // Main hand
        CustomWeapon mainHandWeapon = TriggerHandler.getCustomWeapon(plugin, player.getInventory().getItemInMainHand());
        if (mainHandWeapon != null) activeWeapons.add(mainHandWeapon);
        
        // Armor slots
        ItemStack[] armorContents = player.getInventory().getArmorContents();
        if (armorContents != null) {
            for (ItemStack armor : armorContents) {
                CustomWeapon armorWeapon = TriggerHandler.getCustomWeapon(plugin, armor);
                if (armorWeapon != null) activeWeapons.add(armorWeapon);
            }
        }

        boolean hasAnyPassive = false;
        for (CustomWeapon weapon : activeWeapons) {
            if (!weapon.getPassives().isEmpty()) {
                hasAnyPassive = true;
                for (PassiveEffect pe : weapon.getPassives()) {
                    // Apply potion effect (duration 40 ticks so it stays active during ticks, no particles for clean aesthetics)
                    player.addPotionEffect(new PotionEffect(
                            pe.getType(),
                            40,
                            pe.getAmplifier(),
                            false,
                            false,
                            true
                    ));
                }
            }
        }

        if (hasAnyPassive) {
            playersWithPassives.add(player.getUniqueId());
        } else {
            // If they were tracked, remove their passives
            if (playersWithPassives.remove(player.getUniqueId())) {
                clearPassives(player);
            }
        }
    }

    private void clearPassives(Player player) {
        // We only clear effects that could have been applied by our weapons.
        // To be safe, we check all loaded weapons' passives and remove them if the player has them.
        for (CustomWeapon weapon : plugin.getWeaponRegistry().getWeapons()) {
            for (PassiveEffect pe : weapon.getPassives()) {
                if (player.hasPotionEffect(pe.getType())) {
                    player.removePotionEffect(pe.getType());
                }
            }
        }
    }

    @EventHandler
    public void onSlotChange(PlayerItemHeldEvent event) {
        // Small delay to let inventory update before refreshing
        Bukkit.getScheduler().runTask(plugin, () -> updatePlayerPassives(event.getPlayer()));
    }

    @EventHandler
    public void onSwap(PlayerSwapHandItemsEvent event) {
        Bukkit.getScheduler().runTask(plugin, () -> updatePlayerPassives(event.getPlayer()));
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        playersWithPassives.remove(event.getPlayer().getUniqueId());
    }
}
