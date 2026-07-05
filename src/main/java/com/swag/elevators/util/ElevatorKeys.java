package com.swag.elevators.util;

import com.swag.elevators.SwagElevatorsPlugin;
import org.bukkit.NamespacedKey;

/**
 * Central location for all PDC (PersistentDataContainer) keys used by the plugin.
 *
 * CRITICAL: Keys are initialized lazily to avoid NullPointerException
 * (plugin instance not available at class load time)
 */
public class ElevatorKeys {

    private static NamespacedKey elevatorId;
    private static NamespacedKey chainId;
    private static NamespacedKey floorName;

    // Unique identifier for this specific elevator block
    public static NamespacedKey getElevatorId() {
        if (elevatorId == null) {
            elevatorId = new NamespacedKey(SwagElevatorsPlugin.getInstance(), "elevator_id");
        }
        return elevatorId;
    }

    // Chain ID - links all elevators in the same vertical shaft (same X,Z)
    public static NamespacedKey getChainId() {
        if (chainId == null) {
            chainId = new NamespacedKey(SwagElevatorsPlugin.getInstance(), "chain_id");
        }
        return chainId;
    }

    // Floor name for this elevator (optional, for future features)
    public static NamespacedKey getFloorName() {
        if (floorName == null) {
            floorName = new NamespacedKey(SwagElevatorsPlugin.getInstance(), "floor_name");
        }
        return floorName;
    }

    private ElevatorKeys() {
        // Utility class, prevent instantiation
    }
}