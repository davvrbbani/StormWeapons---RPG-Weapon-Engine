package com.davvrbbani.stormweapons.listener;

import com.davvrbbani.stormweapons.StormWeapons;
import com.davvrbbani.stormweapons.trigger.TriggerType;
import com.davvrbbani.stormweapons.util.TriggerHandler;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerToggleSprintEvent;

public final class SprintListener implements Listener {
    private final StormWeapons plugin;

    public SprintListener(StormWeapons plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onSprint(PlayerToggleSprintEvent event) {
        if (!event.isSprinting()) return; // Trigger when they start sprinting

        Player player = event.getPlayer();
        TriggerHandler.handleTrigger(
                plugin,
                player,
                player.getInventory().getItemInMainHand(),
                TriggerType.SPRINT,
                null,
                player.getLocation(),
                null
        );
    }
}
