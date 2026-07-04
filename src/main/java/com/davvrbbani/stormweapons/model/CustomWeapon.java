package com.davvrbbani.stormweapons.model;

import org.bukkit.Material;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public final class CustomWeapon {
    private final String id;
    private final int version;
    private final Material material;
    private final int customModelData;
    private final String displayName;
    private final List<String> lore;
    private final Map<String, Double> attributes;
    private final List<WeaponAbility> abilities;
    private final List<PassiveEffect> passives;
    private final TrailConfig trail;
    private final List<String> particles;
    
    // New Fields
    private final double projectileSpeedMultiplier;
    private final int projectileSplitAmount;
    private final String rarity;
    private final Map<String, Integer> enchantments;

    public CustomWeapon(String id, int version, Material material, int customModelData,
                        String displayName, List<String> lore,
                        Map<String, Double> attributes, List<WeaponAbility> abilities,
                        List<PassiveEffect> passives, TrailConfig trail, List<String> particles,
                        double projectileSpeedMultiplier, int projectileSplitAmount,
                        String rarity, Map<String, Integer> enchantments) {
        this.id = id;
        this.version = version;
        this.material = material;
        this.customModelData = customModelData;
        this.displayName = displayName;
        this.lore = lore != null ? List.copyOf(lore) : Collections.emptyList();
        this.attributes = attributes != null ? Map.copyOf(attributes) : Collections.emptyMap();
        this.abilities = abilities != null ? List.copyOf(abilities) : Collections.emptyList();
        this.passives = passives != null ? List.copyOf(passives) : Collections.emptyList();
        this.trail = trail;
        this.particles = particles != null ? List.copyOf(particles) : Collections.emptyList();
        this.projectileSpeedMultiplier = projectileSpeedMultiplier;
        this.projectileSplitAmount = projectileSplitAmount;
        this.rarity = rarity != null ? rarity.toUpperCase().trim() : "COMMON";
        this.enchantments = enchantments != null ? Map.copyOf(enchantments) : Collections.emptyMap();
    }

    public String getId() {
        return id;
    }

    public int getVersion() {
        return version;
    }

    public Material getMaterial() {
        return material;
    }

    public int getCustomModelData() {
        return customModelData;
    }

    public String getDisplayName() {
        return displayName;
    }

    public List<String> getLore() {
        return lore;
    }

    public Map<String, Double> getAttributes() {
        return attributes;
    }

    public List<WeaponAbility> getAbilities() {
        return abilities;
    }

    public List<PassiveEffect> getPassives() {
        return passives;
    }

    public TrailConfig getTrail() {
        return trail;
    }

    public List<String> getParticles() {
        return particles;
    }

    public double getProjectileSpeedMultiplier() {
        return projectileSpeedMultiplier;
    }

    public int getProjectileSplitAmount() {
        return projectileSplitAmount;
    }

    public String getRarity() {
        return rarity;
    }

    public Map<String, Integer> getEnchantments() {
        return enchantments;
    }
}
