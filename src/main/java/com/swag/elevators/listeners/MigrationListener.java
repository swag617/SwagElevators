package com.swag.elevators.listeners;

import com.swag.elevators.SwagElevatorsPlugin;
import com.swag.elevators.util.ElevatorKeys;
import org.bukkit.NamespacedKey;
import org.bukkit.block.Block;
import org.bukkit.block.ShulkerBox;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.UUID;

/**
 * Migrates old Elevators plugin blocks to SwagElevators format.
 *
 * Old plugin (v4.0.19) uses:
 * - elevators:elevator-type (REQUIRED)
 * - elevators:instance-key (REQUIRED)
 * - elevators:floor-name (optional)
 * - elevators:supports-protection (optional)
 *
 * We convert to:
 * - swagelevators:elevator_id
 * - swagelevators:chain_id
 * - swagelevators:floor_name
 */
public class MigrationListener implements Listener {

    private final SwagElevatorsPlugin plugin;

    public MigrationListener(SwagElevatorsPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Detect old elevator blocks when player interacts with them
     * This is a passive migration - converts on-use rather than all at once
     */
    @EventHandler(priority = EventPriority.LOWEST)
    public void onInteract(PlayerInteractEvent event) {
        Block block = event.getClickedBlock();
        if (block == null) return;

        if (!(block.getState() instanceof ShulkerBox shulker)) return;

        // Check if this is an old Elevators plugin block
        if (isOldElevator(shulker)) {
            migrateElevator(shulker, block);
        }
    }

    /**
     * Check if shulker has old Elevators plugin tags
     * STRICT: Must have BOTH elevator-type AND instance-key to be considered an old elevator
     */
    private boolean isOldElevator(ShulkerBox shulker) {
        PersistentDataContainer pdc = shulker.getPersistentDataContainer();

        // Already migrated?
        if (pdc.has(ElevatorKeys.getElevatorId(), PersistentDataType.STRING)) {
            return false; // This is already a SwagElevators elevator
        }

        // OLD plugin ALWAYS sets both elevator-type and instance-key
        // Regular shulkers won't have these
        NamespacedKey typeKey = new NamespacedKey("elevators", "elevator-type");
        NamespacedKey instanceKey = new NamespacedKey("elevators", "instance-key");

        // Use type-agnostic has() so we match regardless of how the old plugin stored the value
        return pdc.has(typeKey) && pdc.has(instanceKey);
    }

    /**
     * Migrate old elevator to new format
     */
    private void migrateElevator(ShulkerBox shulker, Block block) {
        PersistentDataContainer pdc = shulker.getPersistentDataContainer();

        // Extract old data if present
        String oldInstanceId = null;
        String oldFloorName = null;

        // Get old instance ID
        NamespacedKey instanceKey = new NamespacedKey("elevators", "instance-key");
        if (pdc.has(instanceKey, PersistentDataType.STRING)) {
            oldInstanceId = pdc.get(instanceKey, PersistentDataType.STRING);
        }

        // Get old floor name
        NamespacedKey floorKey = new NamespacedKey("elevators", "floor-name");
        if (pdc.has(floorKey, PersistentDataType.STRING)) {
            oldFloorName = pdc.get(floorKey, PersistentDataType.STRING);
        }

        // Set new SwagElevators tags
        // If old ID exists, reuse it; otherwise generate new one
        String newElevatorId = (oldInstanceId != null && !oldInstanceId.isEmpty())
                ? oldInstanceId
                : UUID.randomUUID().toString();

        pdc.set(ElevatorKeys.getElevatorId(), PersistentDataType.STRING, newElevatorId);

        // Generate chain ID based on location
        String chainId = block.getWorld().getName() + "_" + block.getX() + "_" + block.getZ();
        pdc.set(ElevatorKeys.getChainId(), PersistentDataType.STRING, chainId);

        // Set floor name (prefer old name if available)
        String floorName = (oldFloorName != null && !oldFloorName.isEmpty())
                ? oldFloorName
                : "Floor " + block.getY();
        pdc.set(ElevatorKeys.getFloorName(), PersistentDataType.STRING, floorName);

        // Remove ALL old keys to clean up
        NamespacedKey[] allOldKeys = {
                new NamespacedKey("elevators", "elevator-type"),
                new NamespacedKey("elevators", "floor-name"),
                new NamespacedKey("elevators", "instance-key"),
                new NamespacedKey("elevators", "supports-protection")
        };

        for (NamespacedKey oldKey : allOldKeys) {
            pdc.remove(oldKey); // remove() is a no-op if the key doesn't exist
        }

        // Save changes
        shulker.update();

        plugin.getLogger().info("Migrated old elevator at " + block.getLocation() + " to SwagElevators format (floor: " + floorName + ")");
    }
}