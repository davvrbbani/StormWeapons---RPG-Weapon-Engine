package com.davvrbbani.stormweapons;

import com.davvrbbani.stormweapons.ability.AbilityRegistry;
import com.davvrbbani.stormweapons.ability.impl.DashAbility;
import com.davvrbbani.stormweapons.ability.impl.FireAbility;
import com.davvrbbani.stormweapons.ability.impl.FreezeAbility;
import com.davvrbbani.stormweapons.ability.impl.LightningAbility;
import com.davvrbbani.stormweapons.command.StormWeaponsCommand;
import com.davvrbbani.stormweapons.listener.*;
import com.davvrbbani.stormweapons.manager.CooldownManager;
import com.davvrbbani.stormweapons.manager.WeaponRegistry;
import org.bukkit.plugin.java.JavaPlugin;

public final class StormWeapons extends JavaPlugin {
    private AbilityRegistry abilityRegistry;
    private CooldownManager cooldownManager;
    private WeaponRegistry weaponRegistry;

    @Override
    public void onEnable() {
        // 1. Initialize registries and managers
        abilityRegistry = new AbilityRegistry();
        cooldownManager = new CooldownManager(this);
        weaponRegistry = new WeaponRegistry(this);

        // 2. Register default abilities
        abilityRegistry.register(new LightningAbility());
        abilityRegistry.register(new FireAbility());
        abilityRegistry.register(new FreezeAbility());
        abilityRegistry.register(new DashAbility());

        // 3. Load Weapon Configurations
        saveDefaultConfig();
        weaponRegistry.loadWeapons();

        // 4. Register commands
        StormWeaponsCommand cmd = new StormWeaponsCommand(this);
        getCommand("stormweapons").setExecutor(cmd);
        getCommand("stormweapons").setTabCompleter(cmd);

        // 5. Register listeners and schedulers
        getServer().getPluginManager().registerEvents(new RightClickListener(this), this);
        getServer().getPluginManager().registerEvents(new LeftClickListener(this), this);
        getServer().getPluginManager().registerEvents(new BowShootListener(this), this);
        getServer().getPluginManager().registerEvents(new ProjectileHitListener(this), this);
        getServer().getPluginManager().registerEvents(new SwapListener(this), this);
        getServer().getPluginManager().registerEvents(new SneakListener(this), this);
        getServer().getPluginManager().registerEvents(new DropListener(this), this);
        getServer().getPluginManager().registerEvents(new SprintListener(this), this);
        getServer().getPluginManager().registerEvents(new KillListener(this), this);
        getServer().getPluginManager().registerEvents(new com.davvrbbani.stormweapons.listener.WeaponGuiListener(this), this);

        // 6. Register upgrades (Holding scheduler, Passives manager, and Armor particles)
        getServer().getPluginManager().registerEvents(new com.davvrbbani.stormweapons.manager.PassiveEffectManager(this), this);
        new com.davvrbbani.stormweapons.manager.HoldTickScheduler(this);
        new com.davvrbbani.stormweapons.manager.ArmorParticleManager(this);
    }

    @Override
    public void onDisable() {
        if (cooldownManager != null) {
            cooldownManager.clearAllCooldowns();
        }
        if (abilityRegistry != null) {
            abilityRegistry.clear();
        }
    }

    public AbilityRegistry getAbilityRegistry() {
        return abilityRegistry;
    }

    public CooldownManager getCooldownManager() {
        return cooldownManager;
    }

    public WeaponRegistry getWeaponRegistry() {
        return weaponRegistry;
    }
}
