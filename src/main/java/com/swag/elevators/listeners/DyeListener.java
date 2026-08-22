package com.swag.elevators.listeners;

import com.swag.elevators.SwagElevatorsPlugin;
import com.swag.elevators.util.ElevatorKeys;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.ShulkerBox;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

/**
 * Allows dyeing elevator shulkers by right-clicking with dye.
 * Preserves all PDC tags when changing color.
 */
public class DyeListener implements Listener {

    private final SwagElevatorsPlugin plugin;

    public DyeListener(SwagElevatorsPlugin plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onDye(PlayerInteractEvent event) {
        // Only right-click on blocks
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) return;

        Block block = event.getClickedBlock();
        if (block == null) return;

        // Must be a shulker box
        if (!(block.getState() instanceof ShulkerBox shulker)) return;

        // Must be an elevator (has our PDC tag)
        if (!shulker.getPersistentDataContainer().has(ElevatorKeys.getElevatorId(), PersistentDataType.STRING)) {
            return;
        }

        Player player = event.getPlayer();
        ItemStack item = event.getItem();
        if (item == null) return;

        // Check permission
        if (!player.hasPermission("swagelevators.dye")) {
            player.sendMessage(ChatColor.RED + plugin.prefix() + "You don't have permission to dye elevators!");
            event.setCancelled(true);
            return;
        }

        // Check if item is a dye
        Material newShulkerColor = getDyeToShulkerMapping(item.getType());
        if (newShulkerColor == null) return; // Not a dye

        // Cancel the event to prevent opening shulker GUI
        event.setCancelled(true);

        // Store PDC data and inventory contents before changing block type —
        // setType() replaces the block entity entirely, so anything not copied here is lost
        String elevatorId = shulker.getPersistentDataContainer().get(ElevatorKeys.getElevatorId(), PersistentDataType.STRING);
        String chainId = shulker.getPersistentDataContainer().get(ElevatorKeys.getChainId(), PersistentDataType.STRING);
        String floorName = shulker.getPersistentDataContainer().get(ElevatorKeys.getFloorName(), PersistentDataType.STRING);
        ItemStack[] storedContents = shulker.getInventory().getContents().clone();

        // Change block type to new color
        block.setType(newShulkerColor);

        // Restore PDC tags and contents on new shulker
        if (!(block.getState() instanceof ShulkerBox newShulker)) return;
        newShulker.getInventory().setContents(storedContents);
        PersistentDataContainer pdc = newShulker.getPersistentDataContainer();

        if (elevatorId != null) {
            pdc.set(ElevatorKeys.getElevatorId(), PersistentDataType.STRING, elevatorId);
        }
        if (chainId != null) {
            pdc.set(ElevatorKeys.getChainId(), PersistentDataType.STRING, chainId);
        }
        if (floorName != null) {
            pdc.set(ElevatorKeys.getFloorName(), PersistentDataType.STRING, floorName);
        }

        newShulker.update();

        // Remove one dye from player's hand (if not creative)
        if (player.getGameMode() != org.bukkit.GameMode.CREATIVE) {
            item.setAmount(item.getAmount() - 1);
        }

        player.sendMessage(ChatColor.GREEN + plugin.prefix() + "Elevator dyed!");
    }

    /**
     * Map dye items to shulker box colors
     */
    private Material getDyeToShulkerMapping(Material dye) {
        return switch (dye) {
            case WHITE_DYE -> Material.WHITE_SHULKER_BOX;
            case ORANGE_DYE -> Material.ORANGE_SHULKER_BOX;
            case MAGENTA_DYE -> Material.MAGENTA_SHULKER_BOX;
            case LIGHT_BLUE_DYE -> Material.LIGHT_BLUE_SHULKER_BOX;
            case YELLOW_DYE -> Material.YELLOW_SHULKER_BOX;
            case LIME_DYE -> Material.LIME_SHULKER_BOX;
            case PINK_DYE -> Material.PINK_SHULKER_BOX;
            case GRAY_DYE -> Material.GRAY_SHULKER_BOX;
            case LIGHT_GRAY_DYE -> Material.LIGHT_GRAY_SHULKER_BOX;
            case CYAN_DYE -> Material.CYAN_SHULKER_BOX;
            case PURPLE_DYE -> Material.PURPLE_SHULKER_BOX;
            case BLUE_DYE -> Material.BLUE_SHULKER_BOX;
            case BROWN_DYE -> Material.BROWN_SHULKER_BOX;
            case GREEN_DYE -> Material.GREEN_SHULKER_BOX;
            case RED_DYE -> Material.RED_SHULKER_BOX;
            case BLACK_DYE -> Material.BLACK_SHULKER_BOX;
            default -> null;
        };
    }
}