package com.davvrbbani.stormweapons.util;

import com.davvrbbani.stormweapons.StormWeapons;
import com.davvrbbani.stormweapons.ability.Ability;
import com.davvrbbani.stormweapons.ability.AbilityContext;
import com.davvrbbani.stormweapons.api.event.WeaponAbilityUseEvent;
import com.davvrbbani.stormweapons.factory.ItemFactory;
import com.davvrbbani.stormweapons.model.CustomWeapon;
import com.davvrbbani.stormweapons.model.WeaponAbility;
import com.davvrbbani.stormweapons.trigger.TriggerType;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import java.util.Locale;
import java.util.concurrent.ThreadLocalRandom;

public final class TriggerHandler {
    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();

    public static CustomWeapon getCustomWeapon(StormWeapons plugin, ItemStack item) {
        if (item == null || !item.hasItemMeta()) return null;
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return null;
        String id = meta.getPersistentDataContainer().get(ItemFactory.getWeaponIdKey(plugin), PersistentDataType.STRING);
        if (id == null) return null;
        return plugin.getWeaponRegistry().getWeapon(id);
    }

    public static void handleTrigger(StormWeapons plugin, Player player, ItemStack item, TriggerType trigger,
                                     Entity targetEntity, Location location, Entity projectile) {
        CustomWeapon weapon = getCustomWeapon(plugin, item);
        if (weapon == null) return;

        for (WeaponAbility ab : weapon.getAbilities()) {
            if (ab.getTrigger() != trigger) continue;

            // Check permission
            if (ab.getPermission() != null && !player.hasPermission(ab.getPermission())) {
                continue;
            }

            // Check chance
            if (ab.getChance() < 100.0) {
                double roll = ThreadLocalRandom.current().nextDouble(100.0);
                if (roll > ab.getChance()) {
                    continue;
                }
            }

            // Check cooldown
            double remaining = plugin.getCooldownManager().getRemainingCooldown(player, weapon, ab);
            if (remaining > 0) {
                String format = String.format(Locale.US, "%.1f", remaining);
                player.sendActionBar(MINI_MESSAGE.deserialize(
                        "<red>✖ " + ab.getAbilityName() + " is on cooldown! (" + format + "s)</red>"
                ));
                continue;
            }

            // Create Context
            AbilityContext context = new AbilityContext.Builder(player, weapon, trigger)
                    .targetEntity(targetEntity)
                    .targetLocation(location)
                    .projectile(projectile)
                    .build();

            // Call Event
            WeaponAbilityUseEvent event = new WeaponAbilityUseEvent(player, weapon, ab, context);
            Bukkit.getPluginManager().callEvent(event);
            if (event.isCancelled()) {
                continue;
            }

            // Apply Cooldown and Execute
            if (plugin.getCooldownManager().applyCooldown(player, weapon, ab)) {
                Ability executor = plugin.getAbilityRegistry().get(ab.getAbilityName());
                if (executor != null) {
                    int repeats = ab.getMetadataInt("repeats", 1);
                    int delay = ab.getMetadataInt("repeat-delay", 0);

                    if (repeats > 1 && delay > 0) {
                        new org.bukkit.scheduler.BukkitRunnable() {
                            int count = 0;

                            @Override
                            public void run() {
                                if (count >= repeats || !player.isOnline()) {
                                    cancel();
                                    return;
                                }
                                executor.execute(context, ab);
                                count++;
                            }
                        }.runTaskTimer(plugin, 0L, (long) delay);
                    } else {
                        executor.execute(context, ab);
                    }
                }
            }
        }
    }
}
