package com.davvrbbani.stormweapons.listener;

import com.davvrbbani.stormweapons.StormWeapons;
import com.davvrbbani.stormweapons.model.CustomWeapon;
import com.davvrbbani.stormweapons.trigger.TriggerType;
import com.davvrbbani.stormweapons.util.TriggerHandler;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ProjectileHitEvent;
import org.bukkit.persistence.PersistentDataType;

public final class ProjectileHitListener implements Listener {
    private final StormWeapons plugin;
    private final NamespacedKey projectileWeaponKey;

    public ProjectileHitListener(StormWeapons plugin) {
        this.plugin = plugin;
        this.projectileWeaponKey = new NamespacedKey(plugin, "proj_weapon_id");
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onProjectileHit(ProjectileHitEvent event) {
        Projectile proj = event.getEntity();
        if (!(proj.getShooter() instanceof Player player)) return;

        // Check if projectile is tagged
        String weaponId = proj.getPersistentDataContainer().get(projectileWeaponKey, PersistentDataType.STRING);
        if (weaponId == null) return;

        CustomWeapon weapon = plugin.getWeaponRegistry().getWeapon(weaponId);
        if (weapon == null) return;

        // Determine hit location
        Location hitLoc = null;
        if (event.getHitBlock() != null) {
            hitLoc = event.getHitBlock().getLocation();
        } else if (event.getHitEntity() != null) {
            hitLoc = event.getHitEntity().getLocation();
        } else {
            hitLoc = proj.getLocation();
        }

        // Get weapon item stack from player's inventory to parse abilities/cooldowns
        // Usually it's in main/off hand or just generic check. Let's create a temp itemstack representation of the custom weapon
        // or check if they are holding it. In either case, the weapon config holds the configuration. Let's pass the actual cached ItemStack
        // for the weapon so that TriggerHandler has the item meta to read/verify.
        var item = plugin.getWeaponRegistry().createWeaponItemStack(weaponId);

        TriggerHandler.handleTrigger(
                plugin,
                player,
                item,
                TriggerType.PROJECTILE_HIT,
                event.getHitEntity(),
                hitLoc,
                proj
        );

        // Remove projectile to prevent multiple triggers (e.g. piercing/bouncing arrows)
        proj.remove();
    }
}
