package com.davvrbbani.stormweapons.listener;

import com.davvrbbani.stormweapons.StormWeapons;
import com.davvrbbani.stormweapons.trigger.TriggerType;
import com.davvrbbani.stormweapons.util.TriggerHandler;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;

public final class LeftClickListener implements Listener {
    private final StormWeapons plugin;

    public LeftClickListener(StormWeapons plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onLeftClick(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;

        Action action = event.getAction();
        if (action == Action.LEFT_CLICK_AIR || action == Action.LEFT_CLICK_BLOCK) {
            TriggerHandler.handleTrigger(
                    plugin,
                    event.getPlayer(),
                    event.getItem(),
                    TriggerType.LEFT_CLICK,
                    null,
                    event.getClickedBlock() != null ? event.getClickedBlock().getLocation() : null,
                    null
            );
        }
    }

    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onEntityDamage(EntityDamageByEntityEvent event) {
        if (event.getDamager() instanceof Player player) {
            // Trigger ENTITY_HIT and LEFT_CLICK
            TriggerHandler.handleTrigger(
                    plugin,
                    player,
                    player.getInventory().getItemInMainHand(),
                    TriggerType.ENTITY_HIT,
                    event.getEntity(),
                    event.getEntity().getLocation(),
                    null
            );

            TriggerHandler.handleTrigger(
                    plugin,
                    player,
                    player.getInventory().getItemInMainHand(),
                    TriggerType.LEFT_CLICK,
                    event.getEntity(),
                    event.getEntity().getLocation(),
                    null
            );
        }
    }
}
