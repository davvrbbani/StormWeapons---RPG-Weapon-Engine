package com.davvrbbani.stormweapons.command;

import com.davvrbbani.stormweapons.StormWeapons;
import com.davvrbbani.stormweapons.model.CustomWeapon;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public final class StormWeaponsCommand implements CommandExecutor, TabCompleter {
    private final StormWeapons plugin;
    private final MiniMessage miniMessage = MiniMessage.miniMessage();

    public StormWeaponsCommand(StormWeapons plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("stormweapons.admin")) {
            sender.sendMessage(miniMessage.deserialize("<red>You do not have permission to use this command.</red>"));
            return true;
        }

        if (args.length == 0) {
            sendHelp(sender);
            return true;
        }

        String sub = args[0].toLowerCase();
        if (sub.equals("reload")) {
            long startTime = System.currentTimeMillis();
            
            // Clear cooldowns on reload to keep states clean
            plugin.getCooldownManager().clearAllCooldowns();
            plugin.getWeaponRegistry().loadWeapons();
            
            long duration = System.currentTimeMillis() - startTime;
            sender.sendMessage(miniMessage.deserialize(
                    "<green>✔ StormWeapons reloaded successfully in " + duration + "ms!</green>"
            ));
            
            // Fire reload event
            plugin.getServer().getPluginManager().callEvent(
                    new com.davvrbbani.stormweapons.api.event.WeaponReloadEvent(
                            plugin.getWeaponRegistry().getWeapons().size(), duration
                    )
            );
            return true;
        }

        if (sub.equals("gui")) {
            if (!(sender instanceof Player player)) {
                sender.sendMessage(miniMessage.deserialize("<red>This command can only be used by players.</red>"));
                return true;
            }
            com.davvrbbani.stormweapons.listener.WeaponGuiListener.openMainMenu(player);
            return true;
        }

        if (sub.equals("list")) {
            sender.sendMessage(miniMessage.deserialize("<gold><bold>StormWeapons List:</bold></gold>"));
            for (CustomWeapon weapon : plugin.getWeaponRegistry().getWeapons()) {
                sender.sendMessage(miniMessage.deserialize(
                        " <yellow>- " + weapon.getId() + "</yellow> <gray>(" + weapon.getMaterial().name() + ")</gray>"
                ));
            }
            return true;
        }

        if (sub.equals("give")) {
            if (args.length < 3) {
                sender.sendMessage(miniMessage.deserialize("<red>Usage: /sw give <player> <weapon_id></red>"));
                return true;
            }

            Player target = Bukkit.getPlayer(args[1]);
            if (target == null) {
                sender.sendMessage(miniMessage.deserialize("<red>Player not found: " + args[1] + "</red>"));
                return true;
            }

            String weaponId = args[2];
            ItemStack item = plugin.getWeaponRegistry().createWeaponItemStack(weaponId);
            if (item == null) {
                sender.sendMessage(miniMessage.deserialize("<red>Unknown weapon ID: " + weaponId + "</red>"));
                return true;
            }

            target.getInventory().addItem(item);
            sender.sendMessage(miniMessage.deserialize(
                    "<green>Gave 1x <white>" + weaponId + "</white> to <white>" + target.getName() + "</white>.</green>"
            ));
            target.sendMessage(miniMessage.deserialize(
                    "<green>You received a custom weapon: <white>" + weaponId + "</white>!</green>"
            ));
            return true;
        }

        sendHelp(sender);
        return true;
    }

    private void sendHelp(CommandSender sender) {
        sender.sendMessage(miniMessage.deserialize("<gold><bold>StormWeapons Help:</bold></gold>"));
        sender.sendMessage(miniMessage.deserialize(" <yellow>/sw reload</yellow> - Reload configurations"));
        sender.sendMessage(miniMessage.deserialize(" <yellow>/sw list</yellow> - List loaded weapons"));
        sender.sendMessage(miniMessage.deserialize(" <yellow>/sw give <player> <weapon_id></yellow> - Give custom weapon"));
        sender.sendMessage(miniMessage.deserialize(" <yellow>/sw gui</yellow> - Open weapon selector GUI"));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("stormweapons.admin")) {
            return Collections.emptyList();
        }

        if (args.length == 1) {
            List<String> list = new ArrayList<>();
            list.add("give");
            list.add("reload");
            list.add("list");
            list.add("gui");
            return filter(list, args[0]);
        }

        if (args.length == 2 && args[0].equalsIgnoreCase("give")) {
            List<String> players = Bukkit.getOnlinePlayers().stream().map(Player::getName).collect(Collectors.toList());
            return filter(players, args[1]);
        }

        if (args.length == 3 && args[0].equalsIgnoreCase("give")) {
            List<String> weapons = plugin.getWeaponRegistry().getWeapons().stream().map(CustomWeapon::getId).collect(Collectors.toList());
            return filter(weapons, args[2]);
        }

        return Collections.emptyList();
    }

    private List<String> filter(List<String> list, String query) {
        if (query == null || query.isBlank()) return list;
        String q = query.toLowerCase();
        return list.stream().filter(s -> s.toLowerCase().startsWith(q)).collect(Collectors.toList());
    }
}
