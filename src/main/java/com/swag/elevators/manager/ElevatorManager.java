package com.swag.elevators.manager;

import com.swag.elevators.SwagElevatorsPlugin;
import com.swag.elevators.util.ElevatorKeys;
import org.bukkit.ChatColor;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.Particle;
import org.bukkit.Sound;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.ShulkerBox;
import org.bukkit.entity.Player;
import org.bukkit.persistence.PersistentDataContainer;
import org.bukkit.persistence.PersistentDataType;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Handles all elevator logic: detection, teleportation, and cooldown management.
 */
public class ElevatorManager {

    private final SwagElevatorsPlugin plugin;
    private final Map<UUID, Long> teleportCooldown = new HashMap<>();

    // Cached NamespacedKeys for old Elevators plugin — allocated once, reused on every block check
    private static final NamespacedKey OLD_KEY_TYPE       = new NamespacedKey("elevators", "elevator-type");
    private static final NamespacedKey OLD_KEY_INSTANCE   = new NamespacedKey("elevators", "instance-key");
    private static final NamespacedKey OLD_KEY_FLOOR      = new NamespacedKey("elevators", "floor-name");
    private static final NamespacedKey OLD_KEY_PROTECTION = new NamespacedKey("elevators", "supports-protection");

    public ElevatorManager(SwagElevatorsPlugin plugin) {
        this.plugin = plugin;
    }

    /**
     * Check if a block is an elevator (shulker with our tag OR old elevator plugin tag).
     * Also handles migration from old Elevators plugin on-the-fly.
     */
    public boolean isElevator(Block block) {
        if (block == null) return false;

        if (!(block.getState() instanceof ShulkerBox shulker)) {
            return false;
        }

        // Check if already a SwagElevators elevator
        if (shulker.getPersistentDataContainer().has(
                ElevatorKeys.getElevatorId(),
                PersistentDataType.STRING
        )) {
            return true;
        }

        // Check if this is an old Elevators plugin elevator and migrate it
        if (isOldElevator(shulker)) {
            migrateElevator(shulker, block);
            return true;
        }

        return false;
    }

    /**
     * Check if shulker has old Elevators plugin tags.
     * STRICT CHECK: Must have BOTH elevator-type AND instance-key to be considered an elevator.
     * Uses type-agnostic has() so matching works regardless of how the old plugin stored the value.
     */
    private boolean isOldElevator(ShulkerBox shulker) {
        PersistentDataContainer pdc = shulker.getPersistentDataContainer();
        return pdc.has(OLD_KEY_TYPE) && pdc.has(OLD_KEY_INSTANCE);
    }

    /**
     * Migrate old elevator to SwagElevators format.
     */
    private void migrateElevator(ShulkerBox shulker, Block block) {
        PersistentDataContainer pdc = shulker.getPersistentDataContainer();

        // Preserve old instance ID if it was stored as a STRING; otherwise generate a new one
        String oldInstanceId = pdc.has(OLD_KEY_INSTANCE, PersistentDataType.STRING)
                ? pdc.get(OLD_KEY_INSTANCE, PersistentDataType.STRING)
                : null;

        String oldFloorName = pdc.has(OLD_KEY_FLOOR, PersistentDataType.STRING)
                ? pdc.get(OLD_KEY_FLOOR, PersistentDataType.STRING)
                : null;

        // Set new SwagElevators tags
        String newElevatorId = (oldInstanceId != null && !oldInstanceId.isEmpty())
                ? oldInstanceId
                : UUID.randomUUID().toString();

        pdc.set(ElevatorKeys.getElevatorId(), PersistentDataType.STRING, newElevatorId);

        String chainId = block.getWorld().getName() + "_" + block.getX() + "_" + block.getZ();
        pdc.set(ElevatorKeys.getChainId(), PersistentDataType.STRING, chainId);

        // Prefer the old plugin's stored floor name, then the shulker's anvil-given name, then an auto Y-based label
        String customName = shulker.getCustomName();
        String floorName;
        if (oldFloorName != null && !oldFloorName.isEmpty()) {
            floorName = oldFloorName;
        } else if (customName != null && !customName.isEmpty()) {
            floorName = customName;
        } else {
            floorName = "Floor " + block.getY();
        }
        pdc.set(ElevatorKeys.getFloorName(), PersistentDataType.STRING, floorName);

        // Remove all old keys — remove() is a no-op if the key doesn't exist
        pdc.remove(OLD_KEY_TYPE);
        pdc.remove(OLD_KEY_INSTANCE);
        pdc.remove(OLD_KEY_FLOOR);
        pdc.remove(OLD_KEY_PROTECTION);

        shulker.update();

        plugin.getLogger().info("Migrated old elevator at " + block.getLocation() + " (floor: " + floorName + ")");
    }

    /**
     * Find the next elevator above the current location.
     */
    public Location findElevatorAbove(Location current) {
        if (current == null || current.getWorld() == null) return null;

        World world = current.getWorld();
        int maxSearchDistance = plugin.getConfig().getInt("elevators.max-search-distance", 256);
        int maxY = Math.min(world.getMaxHeight(), current.getBlockY() + maxSearchDistance);
        int startY = current.getBlockY() + 1;

        for (int y = startY; y <= maxY; y++) {
            Block check = world.getBlockAt(current.getBlockX(), y, current.getBlockZ());

            // Skip non-shulker blocks cheaply before the expensive getState() call
            if (!check.getType().name().contains("SHULKER_BOX")) continue;

            if (isElevator(check)) {
                return check.getLocation().add(0.5, 1.0, 0.5);
            }
        }

        return null;
    }

    /**
     * Find the next elevator below the current location.
     */
    public Location findElevatorBelow(Location current) {
        if (current == null || current.getWorld() == null) return null;

        World world = current.getWorld();
        int maxSearchDistance = plugin.getConfig().getInt("elevators.max-search-distance", 256);
        int minY = Math.max(world.getMinHeight(), current.getBlockY() - maxSearchDistance);
        int startY = current.getBlockY() - 1;

        for (int y = startY; y >= minY; y--) {
            Block check = world.getBlockAt(current.getBlockX(), y, current.getBlockZ());

            // Skip non-shulker blocks cheaply before the expensive getState() call
            if (!check.getType().name().contains("SHULKER_BOX")) continue;

            if (isElevator(check)) {
                return check.getLocation().add(0.5, 1.0, 0.5);
            }
        }

        return null;
    }

    /**
     * Check if destination is safe to teleport to (2 blocks of air above the shulker).
     */
    private boolean isSafeDestination(Location loc) {
        if (loc == null) return false;

        Block feet = loc.getBlock();
        Block head = loc.clone().add(0, 1, 0).getBlock();

        return !feet.getType().isSolid() && !head.getType().isSolid();
    }

    /**
     * Check if player can teleport (cooldown check).
     */
    public boolean canTeleport(Player player) {
        long now = System.currentTimeMillis();
        long lastTeleport = teleportCooldown.getOrDefault(player.getUniqueId(), 0L);
        int cooldownMs = plugin.getConfig().getInt("elevators.cooldown-ms", 200);

        if (now - lastTeleport < cooldownMs) {
            return false;
        }

        teleportCooldown.put(player.getUniqueId(), now);
        return true;
    }

    /**
     * Teleport player upward to next elevator.
     */
    public void teleportUp(Player player, Location currentElevator) {
        if (!canTeleport(player)) return;

        Location destination = findElevatorAbove(currentElevator);

        if (destination == null) {
            String message = plugin.getConfig().getString("elevators.no-floor-above", "&cNo floor above!");
            player.sendMessage(ChatColor.RED + plugin.prefix() + ChatColor.translateAlternateColorCodes('&', message));
            return;
        }

        if (!isSafeDestination(destination)) {
            player.sendMessage(ChatColor.RED + plugin.prefix() + "Destination blocked!");
            return;
        }

        playEffects(player.getLocation());
        player.teleport(destination);
        playEffects(destination);
        announceFloor(player, destination);
    }

    /**
     * Teleport player downward to next elevator.
     */
    public void teleportDown(Player player, Location currentElevator) {
        if (!canTeleport(player)) return;

        Location destination = findElevatorBelow(currentElevator);

        if (destination == null) {
            String message = plugin.getConfig().getString("elevators.no-floor-below", "&cNo floor below!");
            player.sendMessage(ChatColor.RED + plugin.prefix() + ChatColor.translateAlternateColorCodes('&', message));
            return;
        }

        if (!isSafeDestination(destination)) {
            player.sendMessage(ChatColor.RED + plugin.prefix() + "Destination blocked!");
            return;
        }

        playEffects(player.getLocation());
        player.teleport(destination);
        playEffects(destination);
        announceFloor(player, destination);
    }

    /**
     * Show the destination elevator's stored floor name in the action bar, if enabled in config.
     */
    private void announceFloor(Player player, Location destination) {
        if (!plugin.getConfig().getBoolean("elevators.show-floor-name", true)) return;

        Block shulkerBlock = destination.clone().subtract(0.5, 1.0, 0.5).getBlock();
        if (!(shulkerBlock.getState() instanceof ShulkerBox shulker)) return;

        String floorName = shulker.getPersistentDataContainer().get(ElevatorKeys.getFloorName(), PersistentDataType.STRING);
        if (floorName == null) return;

        player.spigot().sendMessage(
                net.md_5.bungee.api.ChatMessageType.ACTION_BAR,
                new net.md_5.bungee.api.chat.TextComponent(ChatColor.translateAlternateColorCodes('&', "&b" + floorName))
        );
    }

    /**
     * Play teleport effects (sound + particles).
     */
    private void playEffects(Location loc) {
        if (loc == null || loc.getWorld() == null) return;

        String soundName = plugin.getConfig().getString("elevators.teleport-sound", "ENTITY_ENDERMAN_TELEPORT");
        try {
            Sound sound = Sound.valueOf(soundName);
            loc.getWorld().playSound(loc, sound, 1.0f, 1.0f);
        } catch (IllegalArgumentException e) {
            plugin.getLogger().warning("Invalid sound in config: " + soundName);
        }

        String particleName = plugin.getConfig().getString("elevators.teleport-particle", "PORTAL");
        int particleCount = plugin.getConfig().getInt("elevators.particle-count", 50);
        try {
            Particle particle = Particle.valueOf(particleName);
            loc.getWorld().spawnParticle(particle, loc, particleCount);
        } catch (IllegalArgumentException e) {
            plugin.getLogger().warning("Invalid particle in config: " + particleName);
        }
    }

    /**
     * Remove a player's cooldown entry — call on player quit to prevent map growth.
     */
    public void removePlayer(UUID playerId) {
        teleportCooldown.remove(playerId);
    }

    /**
     * Cleanup cooldown map on plugin disable.
     */
    public void cleanup() {
        teleportCooldown.clear();
    }
}
