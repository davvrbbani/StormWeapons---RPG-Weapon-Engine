package com.davvrbbani.stormweapons.listener;

import com.davvrbbani.stormweapons.StormWeapons;
import com.davvrbbani.stormweapons.trigger.TriggerType;
import com.davvrbbani.stormweapons.util.TriggerHandler;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;

public final class SwapListener implements Listener {
    private final StormWeapons plugin;

    public SwapListener(StormWeapons plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onSwap(PlayerSwapHandItemsEvent event) {
        Player player = event.getPlayer();
        
        // Trigger for item going to off hand
        TriggerHandler.handleTrigger(
                plugin,
                player,
                event.getOffHandItem(),
                TriggerType.SWAP,
                null,
                player.getLocation(),
                null
        );

        // Trigger for item going to main hand
        TriggerHandler.handleTrigger(
                plugin,
                player,
                event.getMainHandItem(),
                TriggerType.SWAP,
                null,
                player.getLocation(),
                null
        );
    }
}
