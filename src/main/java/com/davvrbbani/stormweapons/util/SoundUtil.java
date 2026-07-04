package com.davvrbbani.stormweapons.util;

import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.World;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class SoundUtil {
    private static final Map<String, Sound> soundCache = new ConcurrentHashMap<>();

    public static Sound getSound(String name) {
        if (name == null) return null;
        return soundCache.computeIfAbsent(name.toUpperCase().trim(), k -> {
            try {
                return Sound.valueOf(k);
            } catch (IllegalArgumentException e) {
                return null;
            }
        });
    }

    public static void playSound(Location loc, String name, float volume, float pitch) {
        if (loc == null || name == null) return;
        Sound sound = getSound(name);
        if (sound == null) return;

        World world = loc.getWorld();
        if (world != null) {
            world.playSound(loc, sound, volume, pitch);
        }
    }
}
