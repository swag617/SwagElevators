package com.swag.elevators.listeners;

import com.swag.elevators.SwagElevatorsPlugin;
import com.swag.elevators.util.ElevatorKeys;
import org.bukkit.ChatColor;
import org.bukkit.NamespacedKey;
import org.bukkit.block.BlockState;
import org.bukkit.block.ShulkerBox;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockDropItemEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.util.Arrays;

/**
 * When an elevator shulker is broken, stamps the dropped item with elevator_marker
 * so that ShulkerPlaceListener will re-tag it as an elevator when it's re-placed.
 */
public class ShulkerBreakListener implements Listener {

    private final SwagElevatorsPlugin plugin;
    private final NamespacedKey markerKey;

    public ShulkerBreakListener(SwagElevatorsPlugin plugin) {
        this.plugin = plugin;
        this.markerKey = new NamespacedKey(plugin, "elevator_marker");
    }

    @EventHandler(priority = EventPriority.NORMAL, ignoreCancelled = true)
    public void onBlockDropItem(BlockDropItemEvent event) {
        BlockState state = event.getBlockState();

        if (!(state instanceof ShulkerBox shulker)) return;

        // Only handle elevator shulkers
        if (!shulker.getPersistentDataContainer().has(ElevatorKeys.getElevatorId(), PersistentDataType.STRING)) {
            plugin.getLogger().info("[SwagElevators] Broken shulker at " + event.getBlock().getLocation() + " is NOT an elevator — skipping.");
            return;
        }

        plugin.getLogger().info("[SwagElevators] Elevator broken at " + event.getBlock().getLocation() + " — stamping " + event.getItems().size() + " dropped item(s).");

        // Stamp elevator_marker, display name, and lore on every dropped item
        for (Item dropped : event.getItems()) {
            ItemStack stack = dropped.getItemStack();
            ItemMeta meta = stack.getItemMeta();
            if (meta == null) continue;
            meta.getPersistentDataContainer().set(markerKey, PersistentDataType.STRING, "true");
            meta.setDisplayName(ChatColor.GOLD + "Elevator Shulker");
            meta.setLore(Arrays.asList(
                    ChatColor.GRAY + "Place to create an elevator",
                    ChatColor.GRAY + "Shift to go down, Jump to go up"
            ));
            stack.setItemMeta(meta);
            dropped.setItemStack(stack);
            plugin.getLogger().info("[SwagElevators] Stamped elevator_marker on dropped " + stack.getType());
        }
    }
}
