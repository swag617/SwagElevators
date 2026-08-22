package com.swag.elevators.listeners;

import com.swag.elevators.SwagElevatorsPlugin;
import com.swag.elevators.util.ElevatorKeys;
import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.ShulkerBox;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.BlockStateMeta;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.UUID;

/**
 * Handles tagging shulker boxes as elevators when placed.
 *
 * Runs at MONITOR so it writes PDC after Bukkit has finished applying
 * the item's BlockEntityTag to the newly placed block entity.
 */
public class ShulkerPlaceListener implements Listener {

    private final SwagElevatorsPlugin plugin;
    private final NamespacedKey markerKey;

    public ShulkerPlaceListener(SwagElevatorsPlugin plugin) {
        this.plugin = plugin;
        this.markerKey = new NamespacedKey(plugin, "elevator_marker");
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onShulkerPlace(BlockPlaceEvent event) {
        if (event.isCancelled()) return;

        Block block = event.getBlockPlaced();
        if (!(block.getState() instanceof ShulkerBox shulker)) return;

        // --- Determine whether this is an elevator item ---

        ItemStack itemInHand = event.getItemInHand();
        if (itemInHand == null || !itemInHand.hasItemMeta()) return;

        ItemMeta itemMeta = itemInHand.getItemMeta();
        if (itemMeta == null) return;

        boolean isElevator = false;

        // Check 1: item-level PDC has elevator_marker
        // (set by /elevators give, or stamped by ShulkerBreakListener when broken)
        if (itemMeta.getPersistentDataContainer().has(markerKey, PersistentDataType.STRING)) {
            isElevator = true;
            plugin.getLogger().info("[SwagElevators] Place detected via elevator_marker on item.");
        }

        // Check 2: item's BlockStateMeta contains elevator_id
        // (block entity PDC survived the break → the item carries it as BlockEntityTag)
        if (!isElevator && itemMeta instanceof BlockStateMeta blockStateMeta) {
            BlockState itemBlockState = blockStateMeta.getBlockState();
            if (itemBlockState instanceof ShulkerBox itemShulker) {
                if (itemShulker.getPersistentDataContainer().has(ElevatorKeys.getElevatorId(), PersistentDataType.STRING)) {
                    isElevator = true;
                    plugin.getLogger().info("[SwagElevators] Place detected via elevator_id in item BlockStateMeta.");
                }
            }
        }

        if (!isElevator) {
            plugin.getLogger().info("[SwagElevators] Placed shulker has no elevator marker — treating as regular shulker.");
            return;
        }

        // --- Tag the placed block ---

        PersistentDataContainer pdc = shulker.getPersistentDataContainer();
        pdc.set(ElevatorKeys.getElevatorId(), PersistentDataType.STRING, UUID.randomUUID().toString());
        pdc.set(ElevatorKeys.getChainId(), PersistentDataType.STRING, generateChainId(block));

        // Use the shulker's anvil-given name as the floor name, if it has one
        String customName = shulker.getCustomName();
        String floorName = (customName != null && !customName.isEmpty()) ? customName : "Floor " + block.getY();
        pdc.set(ElevatorKeys.getFloorName(), PersistentDataType.STRING, floorName);
        shulker.update();

        plugin.getLogger().info("[SwagElevators] Elevator tagged at " + block.getLocation());
        event.getPlayer().sendMessage(ChatColor.GREEN + plugin.prefix() + "Elevator placed!");
    }

    private String generateChainId(Block block) {
        return block.getWorld().getName() + "_" + block.getX() + "_" + block.getZ();
    }
}
