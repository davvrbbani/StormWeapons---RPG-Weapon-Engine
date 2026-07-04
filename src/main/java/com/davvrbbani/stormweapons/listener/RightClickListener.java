package com.davvrbbani.stormweapons.listener;

import com.davvrbbani.stormweapons.StormWeapons;
import com.davvrbbani.stormweapons.trigger.TriggerType;
import com.davvrbbani.stormweapons.util.TriggerHandler;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;

public final class RightClickListener implements Listener {
    private final StormWeapons plugin;

    public RightClickListener(StormWeapons plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onRightClick(PlayerInteractEvent event) {
        if (event.getHand() != EquipmentSlot.HAND) return;
        
        Action action = event.getAction();
        if (action == Action.RIGHT_CLICK_AIR || action == Action.RIGHT_CLICK_BLOCK) {
            TriggerHandler.handleTrigger(
                    plugin,
                    event.getPlayer(),
                    event.getItem(),
                    TriggerType.RIGHT_CLICK,
                    null,
                    event.getClickedBlock() != null ? event.getClickedBlock().getLocation() : null,
                    null
            );
        }
    }
}
