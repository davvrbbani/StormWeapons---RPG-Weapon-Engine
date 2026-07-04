package com.davvrbbani.stormweapons.listener;

import com.davvrbbani.stormweapons.StormWeapons;
import com.davvrbbani.stormweapons.trigger.TriggerType;
import com.davvrbbani.stormweapons.util.TriggerHandler;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerToggleSneakEvent;

public final class SneakListener implements Listener {
    private final StormWeapons plugin;

    public SneakListener(StormWeapons plugin) {
        this.plugin = plugin;
    }

    @EventHandler
    public void onSneak(PlayerToggleSneakEvent event) {
        if (!event.isSneaking()) return; // Trigger when they start sneaking

        Player player = event.getPlayer();
        TriggerHandler.handleTrigger(
                plugin,
                player,
                player.getInventory().getItemInMainHand(),
                TriggerType.SNEAK,
                null,
                player.getLocation(),
                null
        );
    }
}
