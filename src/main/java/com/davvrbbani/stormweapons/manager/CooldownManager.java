package com.davvrbbani.stormweapons.manager;

import com.davvrbbani.stormweapons.StormWeapons;
import com.davvrbbani.stormweapons.api.event.WeaponCooldownFinishEvent;
import com.davvrbbani.stormweapons.api.event.WeaponCooldownStartEvent;
import com.davvrbbani.stormweapons.model.CustomWeapon;
import com.davvrbbani.stormweapons.model.WeaponAbility;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class CooldownManager {
    private final StormWeapons plugin;
    private final MiniMessage miniMessage = MiniMessage.miniMessage();
    
    // UUID -> CooldownKey (weaponId:abilityName) -> Expiration time (millis)
    private final Map<UUID, Map<String, Long>> cooldowns = new ConcurrentHashMap<>();
    private CooldownTask task;

    public CooldownManager(StormWeapons plugin) {
        this.plugin = plugin;
    }

    public double getRemainingCooldown(Player player, CustomWeapon weapon, WeaponAbility ability) {
        UUID uuid = player.getUniqueId();
        Map<String, Long> playerCooldowns = cooldowns.get(uuid);
        if (playerCooldowns == null) return 0.0;

        String key = getCooldownKey(weapon, ability);
        Long expireTime = playerCooldowns.get(key);
        if (expireTime == null) return 0.0;

        long remaining = expireTime - System.currentTimeMillis();
        if (remaining <= 0) {
            playerCooldowns.remove(key);
            if (playerCooldowns.isEmpty()) {
                cooldowns.remove(uuid);
            }
            // Trigger finish event
            plugin.getServer().getPluginManager().callEvent(new WeaponCooldownFinishEvent(player, weapon, ability));
            return 0.0;
        }

        return remaining / 1000.0;
    }

    public boolean applyCooldown(Player player, CustomWeapon weapon, WeaponAbility ability) {
        double duration = ability.getCooldown();
        if (duration <= 0) return true;

        WeaponCooldownStartEvent event = new WeaponCooldownStartEvent(player, weapon, ability, duration);
        plugin.getServer().getPluginManager().callEvent(event);
        if (event.isCancelled()) {
            return false;
        }

        long expireTime = System.currentTimeMillis() + (long) (event.getDuration() * 1000.0);
        cooldowns.computeIfAbsent(player.getUniqueId(), k -> new ConcurrentHashMap<>())
                 .put(getCooldownKey(weapon, ability), expireTime);

        // Ensure task is running to update actionbar
        startTask();
        return true;
    }

    public void clearAllCooldowns() {
        cooldowns.clear();
        stopTask();
    }

    private String getCooldownKey(CustomWeapon weapon, WeaponAbility ability) {
        return weapon.getId() + ":" + ability.getAbilityName();
    }

    private synchronized void startTask() {
        if (task == null) {
            task = new CooldownTask();
            task.runTaskTimerAsynchronously(plugin, 0L, 2L); // Run every 2 ticks (100ms)
        }
    }

    private synchronized void stopTask() {
        if (task != null) {
            task.cancel();
            task = null;
        }
    }

    private class CooldownTask extends BukkitRunnable {
        @Override
        public void run() {
            if (cooldowns.isEmpty()) {
                stopTask();
                return;
            }

            long now = System.currentTimeMillis();
            for (Map.Entry<UUID, Map<String, Long>> playerEntry : cooldowns.entrySet()) {
                UUID uuid = playerEntry.getKey();
                Player player = Bukkit.getPlayer(uuid);
                if (player == null || !player.isOnline()) {
                    cooldowns.remove(uuid);
                    continue;
                }

                Map<String, Long> activeCooldowns = playerEntry.getValue();
                if (activeCooldowns.isEmpty()) {
                    cooldowns.remove(uuid);
                    continue;
                }

                // Compile actionbar display message
                double maxRemaining = 0.0;
                String activeAbilityName = "";

                Iterator<Map.Entry<String, Long>> iterator = activeCooldowns.entrySet().iterator();
                while (iterator.hasNext()) {
                    Map.Entry<String, Long> entry = iterator.next();
                    long remaining = entry.getValue() - now;
                    if (remaining <= 0) {
                        iterator.remove();
                        // Trigger finish event synchronously
                        String[] parts = entry.getKey().split(":");
                        if (parts.length == 2) {
                            String weaponId = parts[0];
                            String abilityName = parts[1];
                            Bukkit.getScheduler().runTask(plugin, () -> {
                                CustomWeapon weapon = plugin.getWeaponRegistry().getWeapon(weaponId);
                                if (weapon != null) {
                                    for (WeaponAbility ab : weapon.getAbilities()) {
                                        if (ab.getAbilityName().equalsIgnoreCase(abilityName)) {
                                            plugin.getServer().getPluginManager().callEvent(
                                                    new WeaponCooldownFinishEvent(player, weapon, ab)
                                            );
                                            break;
                                        }
                                    }
                                }
                            });
                        }
                    } else {
                        double remainingSec = remaining / 1000.0;
                        if (remainingSec > maxRemaining) {
                            maxRemaining = remainingSec;
                            String[] parts = entry.getKey().split(":");
                            activeAbilityName = parts.length == 2 ? parts[1] : entry.getKey();
                        }
                    }
                }

                if (maxRemaining > 0) {
                    // Send action bar message
                    double currentRemaining = maxRemaining;
                    String abilityText = activeAbilityName;
                    
                    // Simple custom bar
                    StringBuilder bar = new StringBuilder();
                    int totalBars = 10;
                    int filledBars = (int) Math.round((currentRemaining / 5.0) * totalBars); // Normalize with 5s max as general reference
                    filledBars = Math.min(totalBars, Math.max(0, filledBars));
                    
                    bar.append("<red>");
                    for (int i = 0; i < filledBars; i++) {
                        bar.append("■");
                    }
                    bar.append("<gray>");
                    for (int i = filledBars; i < totalBars; i++) {
                        bar.append("■");
                    }

                    String format = String.format(Locale.US, "%.1f", currentRemaining);
                    Component barMsg = miniMessage.deserialize(
                            "<red><bold>" + abilityText + "</bold></red> <gray>Cooldown: " + bar.toString() + " <white>" + format + "s</white>"
                    );
                    player.sendActionBar(barMsg);
                }
            }
        }
    }
}
