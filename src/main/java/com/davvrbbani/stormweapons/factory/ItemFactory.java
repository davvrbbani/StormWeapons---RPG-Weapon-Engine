package com.davvrbbani.stormweapons.factory;

import com.davvrbbani.stormweapons.StormWeapons;
import com.davvrbbani.stormweapons.model.CustomWeapon;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.NamespacedKey;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeModifier;
import org.bukkit.inventory.EquipmentSlotGroup;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class ItemFactory {
    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    private static NamespacedKey weaponIdKey;

    public static NamespacedKey getWeaponIdKey(StormWeapons plugin) {
        if (weaponIdKey == null) {
            weaponIdKey = new NamespacedKey(plugin, "weapon_id");
        }
        return weaponIdKey;
    }

    public static ItemStack createItemStack(StormWeapons plugin, CustomWeapon weapon) {
        ItemStack item = new ItemStack(weapon.getMaterial());
        ItemMeta meta = item.getItemMeta();
        if (meta == null) return item;

        // 1. Display Name
        Component display = MINI_MESSAGE.deserialize(weapon.getDisplayName());
        meta.displayName(display);

        // 2. Lore
        if (!weapon.getLore().isEmpty()) {
            List<Component> loreComponents = new ArrayList<>();
            for (String line : weapon.getLore()) {
                loreComponents.add(MINI_MESSAGE.deserialize(line));
            }
            meta.lore(loreComponents);
        }

        // 3. Custom Model Data
        if (weapon.getCustomModelData() > 0) {
            meta.setCustomModelData(weapon.getCustomModelData());
        }

        // 4. Persistent NBT Tag
        meta.getPersistentDataContainer().set(getWeaponIdKey(plugin), PersistentDataType.STRING, weapon.getId());

        // 5. Attributes
        EquipmentSlotGroup slotGroup = EquipmentSlotGroup.HAND;
        String matName = weapon.getMaterial().name();
        if (matName.endsWith("_HELMET")) {
            slotGroup = EquipmentSlotGroup.HEAD;
        } else if (matName.endsWith("_CHESTPLATE")) {
            slotGroup = EquipmentSlotGroup.CHEST;
        } else if (matName.endsWith("_LEGGINGS")) {
            slotGroup = EquipmentSlotGroup.LEGS;
        } else if (matName.endsWith("_BOOTS")) {
            slotGroup = EquipmentSlotGroup.FEET;
        } else if (matName.endsWith("_SHIELD")) {
            slotGroup = EquipmentSlotGroup.OFFHAND;
        }

        for (Map.Entry<String, Double> entry : weapon.getAttributes().entrySet()) {
            Attribute attribute = resolveAttribute(entry.getKey());
            if (attribute != null) {
                // Remove old modifiers of same name to avoid duplicates
                meta.removeAttributeModifier(attribute);

                NamespacedKey modifierKey = new NamespacedKey(plugin, "storm_attr_" + entry.getKey().toLowerCase());
                AttributeModifier modifier = new AttributeModifier(
                        modifierKey,
                        entry.getValue(),
                        AttributeModifier.Operation.ADD_NUMBER,
                        slotGroup
                );
                meta.addAttributeModifier(attribute, modifier);
            }
        }

        // 6. Enchantments
        for (Map.Entry<String, Integer> entry : weapon.getEnchantments().entrySet()) {
            NamespacedKey key = NamespacedKey.minecraft(entry.getKey().toLowerCase());
            org.bukkit.enchantments.Enchantment enchantment = org.bukkit.Registry.ENCHANTMENT.get(key);
            if (enchantment == null) {
                enchantment = org.bukkit.enchantments.Enchantment.getByKey(key);
            }
            if (enchantment == null) {
                enchantment = org.bukkit.enchantments.Enchantment.getByName(entry.getKey().toUpperCase());
            }
            if (enchantment != null) {
                meta.addEnchant(enchantment, entry.getValue(), true);
            }
        }

        item.setItemMeta(meta);
        return item;
    }

    private static Attribute resolveAttribute(String name) {
        name = name.toUpperCase().replace("-", "_").trim();
        switch (name) {
            case "DAMAGE":
            case "ATTACK_DAMAGE":
            case "GENERIC_ATTACK_DAMAGE":
                return Attribute.GENERIC_ATTACK_DAMAGE;
            case "SPEED":
            case "ATTACK_SPEED":
            case "GENERIC_ATTACK_SPEED":
                return Attribute.GENERIC_ATTACK_SPEED;
            case "ARMOR":
            case "GENERIC_ARMOR":
                return Attribute.GENERIC_ARMOR;
            case "HEALTH":
            case "MAX_HEALTH":
            case "GENERIC_MAX_HEALTH":
                return Attribute.GENERIC_MAX_HEALTH;
            case "KNOCKBACK_RESISTANCE":
            case "GENERIC_KNOCKBACK_RESISTANCE":
                return Attribute.GENERIC_KNOCKBACK_RESISTANCE;
            case "MOVEMENT_SPEED":
            case "GENERIC_MOVEMENT_SPEED":
                return Attribute.GENERIC_MOVEMENT_SPEED;
            default:
                try {
                    return Attribute.valueOf(name);
                } catch (IllegalArgumentException e) {
                    return null;
                }
        }
    }
}
