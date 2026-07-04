package com.davvrbbani.stormweapons.manager;

import com.davvrbbani.stormweapons.StormWeapons;
import com.davvrbbani.stormweapons.factory.ItemFactory;
import com.davvrbbani.stormweapons.model.CustomWeapon;
import com.davvrbbani.stormweapons.model.WeaponAbility;
import com.davvrbbani.stormweapons.trigger.TriggerType;
import com.davvrbbani.stormweapons.model.PassiveEffect;
import com.davvrbbani.stormweapons.model.TrailConfig;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.Material;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.inventory.ItemStack;
import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.logging.Logger;

public final class WeaponRegistry {
    private final StormWeapons plugin;
    private final Map<String, CustomWeapon> weapons = new HashMap<>();
    private final Map<String, ItemStack> cachedItems = new HashMap<>();

    public WeaponRegistry(StormWeapons plugin) {
        this.plugin = plugin;
    }

    public void loadWeapons() {
        weapons.clear();
        cachedItems.clear();

        File weaponsDir = new File(plugin.getDataFolder(), "weapons");
        if (!weaponsDir.exists()) {
            weaponsDir.mkdirs();
            // Save example files
            saveDefaultWeapons(weaponsDir);
        }

        File[] files = weaponsDir.listFiles((dir, name) -> name.endsWith(".yml"));
        if (files == null) return;

        Logger logger = plugin.getLogger();
        int loadedCount = 0;
        int failedCount = 0;
        long startTime = System.currentTimeMillis();

        for (File file : files) {
            try {
                CustomWeapon weapon = loadWeaponFromFile(file);
                if (weapon != null) {
                    weapons.put(weapon.getId(), weapon);
                    // Pre-generate and cache ItemStack
                    ItemStack itemStack = ItemFactory.createItemStack(plugin, weapon);
                    cachedItems.put(weapon.getId(), itemStack);
                    loadedCount++;
                    
                    // Trigger load event
                    plugin.getServer().getPluginManager().callEvent(
                            new com.davvrbbani.stormweapons.api.event.WeaponLoadedEvent(weapon)
                    );
                } else {
                    failedCount++;
                }
            } catch (Exception e) {
                logger.severe("Critical error loading weapon file: " + file.getName());
                e.printStackTrace();
                failedCount++;
            }
        }

        long duration = System.currentTimeMillis() - startTime;
        logger.info("StormWeapons Loaded!");
        logger.info("✔ Loaded " + loadedCount + " weapons");
        logger.info("✔ Registered " + plugin.getAbilityRegistry().getRegisteredCount() + " abilities");
        logger.info("✔ Cached " + cachedItems.size() + " ItemStacks");
        if (failedCount > 0) {
            logger.warning("✖ Failed to load " + failedCount + " weapons (check logs above for details)");
        }
        logger.info("✔ Startup completed in " + duration + " ms");
    }

    private CustomWeapon loadWeaponFromFile(File file) {
        Logger logger = plugin.getLogger();
        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);

        // Validation 1: Version check
        if (!config.contains("weapon-version")) {
            logFailedFile(file.getName(), "Missing 'weapon-version' field. Configuration must contain 'weapon-version: 1'");
            return null;
        }
        int version = config.getInt("weapon-version");
        if (version != 1) {
            logFailedFile(file.getName(), "Unsupported weapon-version '" + version + "'. Only version 1 is supported.");
            return null;
        }

        // Validation 2: ID check
        String id = config.getString("id");
        if (id == null || id.isBlank()) {
            logFailedFile(file.getName(), "Missing or empty 'id' field.");
            return null;
        }
        id = id.toLowerCase().trim();
        if (weapons.containsKey(id)) {
            logFailedFile(file.getName(), "Duplicate weapon ID '" + id + "' detected.");
            return null;
        }

        // Validation 3: Material check
        String matStr = config.getString("material");
        if (matStr == null || matStr.isBlank()) {
            logFailedFile(file.getName(), "Missing or empty 'material' field.");
            return null;
        }
        Material material = Material.matchMaterial(matStr);
        if (material == null) {
            logFailedFile(file.getName(), "Invalid Material '" + matStr + "'.");
            return null;
        }

        // Validation 4: Display Name
        String displayName = config.getString("display-name");
        if (displayName == null || displayName.isBlank()) {
            logFailedFile(file.getName(), "Missing or empty 'display-name' field.");
            return null;
        }

        // Read optional Lore
        List<String> lore = config.getStringList("lore");

        // Read Custom Model Data
        int customModelData = config.getInt("custom-model-data", 0);

        // Read Attributes
        Map<String, Double> attributes = new HashMap<>();
        ConfigurationSection attrSection = config.getConfigurationSection("attributes");
        if (attrSection != null) {
            for (String key : attrSection.getKeys(false)) {
                double val = attrSection.getDouble(key);
                if (val < 0) {
                    logger.warning("[" + file.getName() + "] Attribute '" + key + "' has negative value. Allowed, but check if correct.");
                }
                attributes.put(key, val);
            }
        }

        // Parse Passives
        List<PassiveEffect> passives = new ArrayList<>();
        List<?> passivesList = config.getList("passives");
        if (passivesList != null) {
            for (Object obj : passivesList) {
                if (obj instanceof Map<?, ?> map) {
                    String typeStr = String.valueOf(map.get("type"));
                    PotionEffectType type = PotionEffectType.getByName(typeStr.toUpperCase().trim());
                    if (type != null) {
                        int amp = 0;
                        if (map.get("amplifier") instanceof Number num) {
                            amp = num.intValue();
                        }
                        passives.add(new PassiveEffect(type, amp));
                    } else {
                        logger.warning("[" + file.getName() + "] Unknown potion effect type in passives: " + typeStr);
                    }
                }
            }
        }

        // Parse Trail
        TrailConfig trail = null;
        ConfigurationSection trailSec = config.getConfigurationSection("trail");
        if (trailSec != null) {
            String particle = trailSec.getString("particle", "ELECTRIC_SPARK");
            int density = trailSec.getInt("density", 3);
            String ability = trailSec.getString("ability", null);
            int interval = trailSec.getInt("ability-interval-ticks", 5);
            trail = new TrailConfig(particle, density, ability, interval);
        }

        // Parse Abilities
        List<WeaponAbility> abilities = new ArrayList<>();
        ConfigurationSection abSec = config.getConfigurationSection("abilities");
        if (abSec != null) {
            for (String key : abSec.getKeys(false)) {
                ConfigurationSection abilityDef = abSec.getConfigurationSection(key);
                if (abilityDef == null) continue;

                // Validation 5: Trigger Type
                String triggerStr = abilityDef.getString("trigger");
                TriggerType trigger = TriggerType.fromString(triggerStr);
                if (trigger == null) {
                    logFailedFile(file.getName(), "Unknown trigger \"" + triggerStr + "\" on ability \"" + key + "\".");
                    return null;
                }

                // Validation 6: Ability Type
                String abilityType = abilityDef.getString("type");
                if (abilityType == null || abilityType.isBlank()) {
                    logFailedFile(file.getName(), "Missing ability 'type' on ability \"" + key + "\".");
                    return null;
                }
                abilityType = abilityType.toUpperCase();
                if (plugin.getAbilityRegistry().get(abilityType) == null) {
                    logFailedFile(file.getName(), "Unknown ability type \"" + abilityType + "\" on ability \"" + key + "\".");
                    return null;
                }

                // Validation 7: Bounds checks
                double cooldown = abilityDef.getDouble("cooldown", 0.0);
                if (cooldown < 0) {
                    logFailedFile(file.getName(), "Negative cooldown (" + cooldown + ") is invalid on ability \"" + key + "\".");
                    return null;
                }

                double chance = abilityDef.getDouble("chance", 100.0);
                if (chance < 0 || chance > 100) {
                    logFailedFile(file.getName(), "Chance (" + chance + ") must be between 0 and 100 on ability \"" + key + "\".");
                    return null;
                }

                double radius = abilityDef.getDouble("radius", 0.0);
                double damage = abilityDef.getDouble("damage", 0.0);
                String permission = abilityDef.getString("permission", null);

                // Collect remaining fields as generic metadata
                Map<String, Object> metadata = new HashMap<>();
                for (String abKey : abilityDef.getKeys(false)) {
                    if (abKey.equals("trigger") || abKey.equals("type") || abKey.equals("cooldown") || 
                        abKey.equals("chance") || abKey.equals("radius") || abKey.equals("damage") || 
                        abKey.equals("permission")) {
                        continue;
                    }
                    metadata.put(abKey, abilityDef.get(abKey));
                }

                abilities.add(new WeaponAbility(trigger, abilityType, cooldown, chance, radius, damage, permission, metadata));
            }
        }

        // Parse particles list from root
        List<String> particles = config.getStringList("particles");

        // Parse Rarity
        String rarity = config.getString("rarity");
        if (rarity == null || rarity.isBlank()) {
            for (String line : lore) {
                String upper = line.toUpperCase();
                if (upper.contains("COMMON")) { rarity = "COMMON"; break; }
                else if (upper.contains("RARE")) { rarity = "RARE"; break; }
                else if (upper.contains("EPIC")) { rarity = "EPIC"; break; }
                else if (upper.contains("LEGENDARY") || upper.contains("LEGENDA") || upper.contains("MITOS")) { rarity = "LEGENDARY"; break; }
                else if (upper.contains("MYTHIC")) { rarity = "MYTHIC"; break; }
                else if (upper.contains("GOD")) { rarity = "GOD"; break; }
            }
        }
        if (rarity == null || rarity.isBlank()) {
            rarity = "COMMON";
        }

        // Parse projectile options
        double speedMult = config.getDouble("projectile-speed-multiplier", 1.0);
        int splitAmount = config.getInt("projectile-split-amount", 1);

        // Parse Enchantments
        Map<String, Integer> enchantments = new HashMap<>();
        ConfigurationSection enchantSection = config.getConfigurationSection("enchantments");
        if (enchantSection != null) {
            for (String key : enchantSection.getKeys(false)) {
                int level = enchantSection.getInt(key);
                enchantments.put(key.toLowerCase(), level);
            }
        }

        return new CustomWeapon(id, version, material, customModelData, displayName, lore, attributes, abilities, passives, trail, particles, speedMult, splitAmount, rarity, enchantments);
    }

    private void logFailedFile(String fileName, String reason) {
        Logger logger = plugin.getLogger();
        logger.severe("\n[StormWeapons] Failed loading " + fileName + "\nReason:\n" + reason + "\n");
    }

    private void saveDefaultWeapons(File weaponsDir) {
        try {
            plugin.saveResource("weapons/ex_sword.yml", false);
            plugin.saveResource("weapons/ex_bow.yml", false);
        } catch (IllegalArgumentException e) {
            // If resource is not packed, write basic files manually
            writeBasicTemplateFiles(weaponsDir);
        }
    }

    private void writeBasicTemplateFiles(File weaponsDir) {
        // Will be created when resource folder is populated
    }

    public CustomWeapon getWeapon(String id) {
        if (id == null) return null;
        return weapons.get(id.toLowerCase());
    }

    public ItemStack createWeaponItemStack(String id) {
        ItemStack cached = cachedItems.get(id.toLowerCase());
        return cached != null ? cached.clone() : null;
    }

    public Collection<CustomWeapon> getWeapons() {
        return weapons.values();
    }
}
