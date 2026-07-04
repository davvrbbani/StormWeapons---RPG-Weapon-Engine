package com.davvrbbani.stormweapons.listener;

import com.davvrbbani.stormweapons.StormWeapons;
import com.davvrbbani.stormweapons.model.CustomWeapon;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Sound;
import org.bukkit.persistence.PersistentDataType;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.InventoryHolder;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import java.util.Collection;
import java.util.List;

public final class WeaponGuiListener implements Listener {
    private final StormWeapons plugin;
    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();

    public WeaponGuiListener(StormWeapons plugin) {
        this.plugin = plugin;
    }

    public static class WeaponGuiHolder implements InventoryHolder {
        private final String category; // null for main category menu, otherwise rarity name

        public WeaponGuiHolder(String category) {
            this.category = category;
        }

        public String getCategory() {
            return category;
        }

        @Override
        public Inventory getInventory() {
            return null;
        }
    }

    @EventHandler
    public void onInventoryClick(InventoryClickEvent event) {
        InventoryHolder holder = event.getInventory().getHolder();
        if (!(holder instanceof WeaponGuiHolder guiHolder)) {
            return;
        }

        event.setCancelled(true); // Prevent taking item

        if (!(event.getWhoClicked() instanceof Player player)) {
            return;
        }

        ItemStack clickedItem = event.getCurrentItem();
        if (clickedItem == null || clickedItem.getType() == Material.AIR) {
            return;
        }

        String category = guiHolder.getCategory();

        if (category == null) {
            // Clicked in Main Category Menu
            ItemMeta meta = clickedItem.getItemMeta();
            if (meta == null || !meta.hasCustomModelData()) {
                // Background pane
                return;
            }

            int cmd = meta.getCustomModelData();
            String selectedCategory = null;
            switch (cmd) {
                case 20001 -> selectedCategory = "COMMON";
                case 20002 -> selectedCategory = "RARE";
                case 20003 -> selectedCategory = "EPIC";
                case 20004 -> selectedCategory = "LEGENDARY";
                case 20005 -> selectedCategory = "MYTHIC";
                case 20006 -> selectedCategory = "GOD";
            }

            if (selectedCategory != null) {
                openCategoryInventory(player, selectedCategory);
                player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1.0f);
            }
        } else {
            // Clicked in Category Sub-Menu
            if (clickedItem.getType() == Material.BARRIER) {
                // Back Button
                openMainMenu(player);
                player.playSound(player.getLocation(), Sound.UI_BUTTON_CLICK, 0.5f, 1.0f);
                return;
            }

            // Check if it's a weapon
            ItemMeta meta = clickedItem.getItemMeta();
            if (meta == null) return;
            
            // Get weapon ID
            NamespacedKey key = com.davvrbbani.stormweapons.factory.ItemFactory.getWeaponIdKey(plugin);
            if (meta.getPersistentDataContainer().has(key, PersistentDataType.STRING)) {
                String weaponId = meta.getPersistentDataContainer().get(key, PersistentDataType.STRING);
                ItemStack weaponItem = plugin.getWeaponRegistry().createWeaponItemStack(weaponId);
                if (weaponItem != null) {
                    player.getInventory().addItem(weaponItem);
                    player.sendMessage(MINI_MESSAGE.deserialize("<green>✔ Berhasil mengambil " + weaponId + "!</green>"));
                    player.playSound(player.getLocation(), Sound.ENTITY_ITEM_PICKUP, 0.6f, 1.2f);
                }
            }
        }
    }

    public static void openMainMenu(Player player) {
        Inventory inv = Bukkit.createInventory(
                new WeaponGuiHolder(null),
                27,
                MINI_MESSAGE.deserialize("<gradient:#FF8C00:#FF007F><bold>StormWeapons Categories</bold></gradient>")
        );

        // Fill background with grey glass pane
        ItemStack bg = new ItemStack(Material.GRAY_STAINED_GLASS_PANE);
        ItemMeta bgMeta = bg.getItemMeta();
        if (bgMeta != null) {
            bgMeta.displayName(Component.empty());
            bg.setItemMeta(bgMeta);
        }
        for (int i = 0; i < inv.getSize(); i++) {
            inv.setItem(i, bg);
        }

        // Add Categories in the middle
        inv.setItem(10, createCategoryItem(Material.WOODEN_SWORD, 20001, "<gray><bold>COMMON WEAPONS</bold></gray>"));
        inv.setItem(11, createCategoryItem(Material.STONE_SWORD, 20002, "<blue><bold>RARE WEAPONS</bold></blue>"));
        inv.setItem(12, createCategoryItem(Material.IRON_SWORD, 20003, "<dark_purple><bold>EPIC WEAPONS</bold></dark_purple>"));
        inv.setItem(13, createCategoryItem(Material.GOLDEN_SWORD, 20004, "<gold><bold>LEGENDARY WEAPONS</bold></gold>"));
        inv.setItem(14, createCategoryItem(Material.DIAMOND_SWORD, 20005, "<gradient:#FF007F:#7F00FF><bold>MYTHIC WEAPONS</bold></gradient>"));
        inv.setItem(15, createCategoryItem(Material.NETHERITE_SWORD, 20006, "<gradient:#7DF9FF:#00BFFF><bold>GOD WEAPONS</bold></gradient>"));

        player.openInventory(inv);
    }

    private void openCategoryInventory(Player player, String category) {
        Inventory inv = Bukkit.createInventory(
                new WeaponGuiHolder(category),
                54,
                MINI_MESSAGE.deserialize("<gradient:#7DF9FF:#00BFFF><bold>StormWeapons » " + category + "</bold></gradient>")
        );

        // Add Weapons belonging to this category
        Collection<CustomWeapon> weapons = plugin.getWeaponRegistry().getWeapons();
        int index = 0;
        for (CustomWeapon weapon : weapons) {
            if (weapon.getRarity().equals(category)) {
                ItemStack item = plugin.getWeaponRegistry().createWeaponItemStack(weapon.getId());
                if (item != null && index < 45) {
                    inv.setItem(index++, item);
                }
            }
        }

        // Fill slots 45-53 with black panes
        ItemStack bg = new ItemStack(Material.BLACK_STAINED_GLASS_PANE);
        ItemMeta bgMeta = bg.getItemMeta();
        if (bgMeta != null) {
            bgMeta.displayName(Component.empty());
            bg.setItemMeta(bgMeta);
        }
        for (int i = 45; i < 54; i++) {
            inv.setItem(i, bg);
        }

        // Add Back Button at 49
        ItemStack back = new ItemStack(Material.BARRIER);
        ItemMeta backMeta = back.getItemMeta();
        if (backMeta != null) {
            backMeta.displayName(MINI_MESSAGE.deserialize("<red><bold>« Kembali ke Menu Utama</bold></red>"));
            back.setItemMeta(backMeta);
        }
        inv.setItem(49, back);

        player.openInventory(inv);
    }

    private static ItemStack createCategoryItem(Material material, int customModelData, String name) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            meta.displayName(MINI_MESSAGE.deserialize(name));
            meta.setCustomModelData(customModelData);
            // Hide standard attributes for cleaner look
            meta.addItemFlags(org.bukkit.inventory.ItemFlag.HIDE_ATTRIBUTES);
            item.setItemMeta(meta);
        }
        return item;
    }
}
