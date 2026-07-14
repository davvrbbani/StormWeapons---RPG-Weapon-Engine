package com.davvrbbani.stormweapons.util;

import org.bukkit.Location;
import org.bukkit.Particle;
import org.bukkit.World;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class ParticleUtil {
    private static final Map<String, Particle> particleCache = new ConcurrentHashMap<>();

    public static Particle getParticle(String name) {
        if (name == null) return null;
        return particleCache.computeIfAbsent(name.toUpperCase().trim(), k -> {
            try {
                // Compatibility mapping
                if (k.equals("REDSTONE")) return Particle.DUST; // compatibility for older configurations
                return Particle.valueOf(k);
            } catch (IllegalArgumentException e) {
                return null;
            }
        });
    }

    public static void spawnParticle(Location loc, String name, int count, double ox, double oy, double oz, double speed) {
        if (loc == null || name == null) return;
        Particle particle = getParticle(name);
        if (particle == null) return;

        World world = loc.getWorld();
        if (world != null) {
            try {
                world.spawnParticle(particle, loc, count, ox, oy, oz, speed);
            } catch (IllegalArgumentException e) {
                // Silently ignore particles that require extra data parameters (like color or spell data)
                // to prevent console spam and server lag.
            }
        }
    }
}
