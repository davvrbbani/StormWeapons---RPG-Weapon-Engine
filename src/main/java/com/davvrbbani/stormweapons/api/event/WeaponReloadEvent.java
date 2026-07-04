package com.davvrbbani.stormweapons.api.event;

import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class WeaponReloadEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();
    
    private final int totalLoaded;
    private final long durationMs;

    public WeaponReloadEvent(int totalLoaded, long durationMs) {
        this.totalLoaded = totalLoaded;
        this.durationMs = durationMs;
    }

    public int getTotalLoaded() {
        return totalLoaded;
    }

    public long getDurationMs() {
        return durationMs;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
