package com.davvrbbani.stormweapons.listener;

import com.davvrbbani.stormweapons.StormWeapons;
import com.davvrbbani.stormweapons.trigger.TriggerType;
import com.davvrbbani.stormweapons.util.TriggerHandler;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;

public final class KillListener implements Listener {
    private final StormWeapons plugin;

    public KillListener(StormWeapons plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onKill(EntityDeathEvent event) {
        Player killer = event.getEntity().getKiller();
        if (killer == null) return;

        TriggerHandler.handleTrigger(
                plugin,
                killer,
                killer.getInventory().getItemInMainHand(),
                TriggerType.KILL,
                event.getEntity(),
                event.getEntity().getLocation(),
                null
        );
    }
}
