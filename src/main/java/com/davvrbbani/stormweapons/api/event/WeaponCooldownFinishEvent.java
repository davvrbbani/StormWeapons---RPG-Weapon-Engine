package com.davvrbbani.stormweapons.api.event;

import com.davvrbbani.stormweapons.model.CustomWeapon;
import com.davvrbbani.stormweapons.model.WeaponAbility;
import org.bukkit.entity.Player;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

public class WeaponCooldownFinishEvent extends Event {
    private static final HandlerList HANDLERS = new HandlerList();

    private final Player player;
    private final CustomWeapon weapon;
    private final WeaponAbility ability;

    public WeaponCooldownFinishEvent(Player player, CustomWeapon weapon, WeaponAbility ability) {
        this.player = player;
        this.weapon = weapon;
        this.ability = ability;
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

    @Override
    public HandlerList getHandlers() {
        return HANDLERS;
    }

    public static HandlerList getHandlerList() {
        return HANDLERS;
    }
}
