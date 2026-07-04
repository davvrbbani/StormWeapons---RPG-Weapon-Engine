package com.davvrbbani.stormweapons.manager;

import com.davvrbbani.stormweapons.StormWeapons;
import com.davvrbbani.stormweapons.model.CustomWeapon;
import com.davvrbbani.stormweapons.trigger.TriggerType;
import com.davvrbbani.stormweapons.util.TriggerHandler;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

public final class HoldTickScheduler {
    private final StormWeapons plugin;

    public HoldTickScheduler(StormWeapons plugin) {
        this.plugin = plugin;

        new BukkitRunnable() {
            @Override
            public void run() {
                for (Player player : Bukkit.getOnlinePlayers()) {
                    if (player.isHandRaised()) {
                        ItemStack item = player.getInventory().getItemInMainHand();
                        CustomWeapon weapon = TriggerHandler.getCustomWeapon(plugin, item);
                        if (weapon != null) {
                            TriggerHandler.handleTrigger(
                                    plugin,
                                    player,
                                    item,
                                    TriggerType.HOLDING,
                                    null,
                                    player.getLocation(),
                                    null
                            );
                        }
                    }
                }
            }
        }.runTaskTimer(plugin, 5L, 5L); // Tick every 5 ticks
    }
}
