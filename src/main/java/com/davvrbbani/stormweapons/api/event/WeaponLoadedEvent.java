package com.davvrbbani.stormweapons.api.event;

import com.davvrbbani.stormweapons.model.CustomWeapon;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class WeaponLoadedEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    private final CustomWeapon weapon;

    public WeaponLoadedEvent(CustomWeapon weapon) {
        this.weapon = weapon;
    }

    public CustomWeapon getWeapon() {
        return weapon;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
