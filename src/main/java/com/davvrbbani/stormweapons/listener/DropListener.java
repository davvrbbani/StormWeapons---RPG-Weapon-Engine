package com.davvrbbani.stormweapons.listener;

import com.davvrbbani.stormweapons.StormWeapons;
import com.davvrbbani.stormweapons.model.CustomWeapon;
import com.davvrbbani.stormweapons.trigger.TriggerType;
import com.davvrbbani.stormweapons.util.TriggerHandler;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.inventory.ItemStack;

public final class DropListener implements Listener {
    private final StormWeapons plugin;

    public DropListener(StormWeapons plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onDrop(PlayerDropItemEvent event) {
        Player player = event.getPlayer();
        ItemStack item = event.getItemDrop().getItemStack();

        CustomWeapon weapon = TriggerHandler.getCustomWeapon(plugin, item);
        if (weapon == null) return;

        // Check if weapon has DROP trigger bound
        boolean hasDropTrigger = weapon.getAbilities().stream()
                .anyMatch(ab -> ab.getTrigger() == TriggerType.DROP);

        if (hasDropTrigger) {
            // Cancel drop to keep weapon in inventory, then execute
            event.setCancelled(true);

            TriggerHandler.handleTrigger(
                    plugin,
                    player,
                    item,
                    TriggerType.DROP,
                    null,
                    player.getLocation(),
                    null
            );
        }
    }
}
