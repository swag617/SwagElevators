package com.swag.elevators.command;

import com.swag.elevators.SwagElevatorsPlugin;
import com.swag.elevators.util.ElevatorKeys;
import org.bukkit.Bukkit;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Handles /swagelevator command for giving elevator shulkers to players
 */
public class ElevatorCommand implements CommandExecutor, TabCompleter {

    private final SwagElevatorsPlugin plugin;

    public ElevatorCommand(SwagElevatorsPlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        // Permission check
        if (!sender.hasPermission("swagelevators.give")) {
            sender.sendMessage(ChatColor.RED + plugin.prefix() + "You don't have permission to use this command!");
            return true;
        }

        // /elevators give <player> [color] [amount]
        // Args: "give" (required), player name (required), color (optional), amount (optional)

        if (args.length == 0) {
            sender.sendMessage(ChatColor.RED + plugin.prefix() + "Usage: /elevators give <player> [color] [amount]");
            sender.sendMessage(ChatColor.YELLOW + plugin.prefix() + "Available colors: white, orange, magenta, light_blue, yellow, lime, pink, gray, light_gray, cyan, purple, blue, brown, green, red, black");
            sender.sendMessage(ChatColor.YELLOW + plugin.prefix() + "Amount: 1-64 (default: 1)");
            return true;
        }

        // First arg must be "give"
        if (!args[0].equalsIgnoreCase("give")) {
            sender.sendMessage(ChatColor.RED + plugin.prefix() + "Unknown subcommand: " + args[0]);
            sender.sendMessage(ChatColor.YELLOW + plugin.prefix() + "Usage: /elevators give <player> [color] [amount]");
            return true;
        }

        // Second arg must be player name
        if (args.length < 2) {
            sender.sendMessage(ChatColor.RED + plugin.prefix() + "Usage: /elevators give <player> [color] [amount]");
            return true;
        }

        String playerName = args[1];
        Player target = Bukkit.getPlayer(playerName);

        if (target == null) {
            sender.sendMessage(ChatColor.RED + plugin.prefix() + "Player not found: " + playerName);
            return true;
        }

        // Parse color (optional third arg)
        Material shulkerType = Material.PURPLE_SHULKER_BOX; // Default to purple

        if (args.length >= 3) {
            String colorArg = args[2].toUpperCase().replace(" ", "_");
            Material parsedColor = parseShulkerColor(colorArg);

            if (parsedColor == null) {
                sender.sendMessage(ChatColor.RED + plugin.prefix() + "Invalid color: " + args[2]);
                sender.sendMessage(ChatColor.YELLOW + plugin.prefix() + "Available colors: white, orange, magenta, light_blue, yellow, lime, pink, gray, light_gray, cyan, purple, blue, brown, green, red, black");
                return true;
            }

            shulkerType = parsedColor;
        }

        // Parse amount (optional fourth arg)
        int amount = 1; // Default to 1

        if (args.length >= 4) {
            try {
                amount = Integer.parseInt(args[3]);

                if (amount < 1 || amount > 64) {
                    sender.sendMessage(ChatColor.RED + plugin.prefix() + "Amount must be between 1 and 64!");
                    return true;
                }
            } catch (NumberFormatException e) {
                sender.sendMessage(ChatColor.RED + plugin.prefix() + "Invalid amount: " + args[3]);
                sender.sendMessage(ChatColor.YELLOW + plugin.prefix() + "Amount must be a number between 1 and 64!");
                return true;
            }
        }

        // Create elevator shulker item
        ItemStack elevator = createElevatorItem(shulkerType, amount);

        // Give to player — addItem returns any items that didn't fit
        Map<Integer, ItemStack> leftover = target.getInventory().addItem(elevator);

        String plural = amount > 1 ? "s" : "";
        if (leftover.isEmpty()) {
            target.sendMessage(ChatColor.GREEN + plugin.prefix() + "You received " + amount + " elevator shulker" + plural + "!");
            if (!target.equals(sender)) {
                sender.sendMessage(ChatColor.GREEN + plugin.prefix() + "Gave " + amount + " elevator shulker" + plural + " to " + target.getName());
            }
        } else {
            // Drop anything that couldn't fit in inventory
            for (ItemStack remaining : leftover.values()) {
                target.getWorld().dropItemNaturally(target.getLocation(), remaining);
            }
            target.sendMessage(ChatColor.YELLOW + plugin.prefix() + "Inventory full! Some elevator shulkers were dropped at your feet.");
            if (!target.equals(sender)) {
                sender.sendMessage(ChatColor.YELLOW + plugin.prefix() + "Gave elevator shulkers to " + target.getName() + " (some dropped on ground)");
            }
        }

        return true;
    }

    /**
     * Create an elevator shulker item with marker tag
     * The marker tag tells ShulkerPlaceListener that this is an elevator, not a storage shulker
     */
    private ItemStack createElevatorItem(Material shulkerType, int amount) {
        ItemStack item = new ItemStack(shulkerType, amount);

        // Add marker tag to the ITEM (not the block)
        // This tells the place listener "this is an elevator shulker"
        org.bukkit.inventory.meta.ItemMeta meta = item.getItemMeta();
        if (meta != null) {
            org.bukkit.NamespacedKey markerKey = new org.bukkit.NamespacedKey(plugin, "elevator_marker");
            meta.getPersistentDataContainer().set(
                    markerKey,
                    PersistentDataType.STRING,
                    "true"
            );

            // Optional: Add name and lore to make it clear
            meta.setDisplayName(ChatColor.GOLD + "Elevator Shulker");
            meta.setLore(java.util.Arrays.asList(
                    ChatColor.GRAY + "Place to create an elevator",
                    ChatColor.GRAY + "Shift to go down, Jump to go up"
            ));

            item.setItemMeta(meta);
        }

        return item;
    }

    /**
     * Parse color name to shulker box material
     */
    private Material parseShulkerColor(String color) {
        return switch (color) {
            case "WHITE" -> Material.WHITE_SHULKER_BOX;
            case "ORANGE" -> Material.ORANGE_SHULKER_BOX;
            case "MAGENTA" -> Material.MAGENTA_SHULKER_BOX;
            case "LIGHT_BLUE", "LIGHTBLUE" -> Material.LIGHT_BLUE_SHULKER_BOX;
            case "YELLOW" -> Material.YELLOW_SHULKER_BOX;
            case "LIME" -> Material.LIME_SHULKER_BOX;
            case "PINK" -> Material.PINK_SHULKER_BOX;
            case "GRAY" -> Material.GRAY_SHULKER_BOX;
            case "LIGHT_GRAY", "LIGHTGRAY" -> Material.LIGHT_GRAY_SHULKER_BOX;
            case "CYAN" -> Material.CYAN_SHULKER_BOX;
            case "PURPLE" -> Material.PURPLE_SHULKER_BOX;
            case "BLUE" -> Material.BLUE_SHULKER_BOX;
            case "BROWN" -> Material.BROWN_SHULKER_BOX;
            case "GREEN" -> Material.GREEN_SHULKER_BOX;
            case "RED" -> Material.RED_SHULKER_BOX;
            case "BLACK" -> Material.BLACK_SHULKER_BOX;
            default -> null;
        };
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        List<String> completions = new ArrayList<>();

        if (args.length == 1) {
            // Tab complete subcommands
            if ("give".startsWith(args[0].toLowerCase())) {
                completions.add("give");
            }
        } else if (args.length == 2 && args[0].equalsIgnoreCase("give")) {
            // Tab complete player names
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (player.getName().toLowerCase().startsWith(args[1].toLowerCase())) {
                    completions.add(player.getName());
                }
            }
        } else if (args.length == 3 && args[0].equalsIgnoreCase("give")) {
            // Tab complete colors
            List<String> colors = List.of(
                    "white", "orange", "magenta", "light_blue", "yellow", "lime",
                    "pink", "gray", "light_gray", "cyan", "purple", "blue",
                    "brown", "green", "red", "black"
            );

            for (String color : colors) {
                if (color.toLowerCase().startsWith(args[2].toLowerCase())) {
                    completions.add(color);
                }
            }
        } else if (args.length == 4 && args[0].equalsIgnoreCase("give")) {
            // Tab complete amounts
            completions.add("1");
            completions.add("8");
            completions.add("16");
            completions.add("32");
            completions.add("64");
        }

        return completions;
    }
}