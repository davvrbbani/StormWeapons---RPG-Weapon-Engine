package com.davvrbbani.stormweapons.api.event;

import com.davvrbbani.stormweapons.model.CustomWeapon;
import com.davvrbbani.stormweapons.model.WeaponAbility;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class WeaponCooldownStartEvent extends Event implements Cancellable {
    private static final HandlerList HANDLERS = new HandlerList();
    private boolean cancelled = false;

    private final Player player;
    private final CustomWeapon weapon;
    private final WeaponAbility ability;
    private double duration;

    public WeaponCooldownStartEvent(Player player, CustomWeapon weapon, WeaponAbility ability, double duration) {
        this.player = player;
        this.weapon = weapon;
        this.ability = ability;
        this.duration = duration;
    }

    public Player getPlayer() {
        return player;
    }

    public CustomWeapon getWeapon() {
        return weapon;
    }

    public WeaponAbility getAbility() {
        return ability;
    }

    public double getDuration() {
        return duration;
    }

    public void setDuration(double duration) {
        this.duration = duration;
    }

    @Override
    public boolean isCancelled() {
        return cancelled;
    }

    @Override
    public void setCancelled(boolean cancel) {
        this.cancelled = cancel;
    }

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
