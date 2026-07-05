package com.swag.elevators.listeners;

import com.swag.elevators.SwagElevatorsPlugin;
import com.swag.elevators.manager.ElevatorManager;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerToggleSneakEvent;

/**
 * Handles elevator usage: jump to go up, sneak to go down.
 */
public class ElevatorUseListener implements Listener {

    private final SwagElevatorsPlugin plugin;
    private final ElevatorManager manager;

    public ElevatorUseListener(SwagElevatorsPlugin plugin) {
        this.plugin = plugin;
        this.manager = plugin.getElevatorManager();
    }

    /**
     * Handle SNEAK = teleport DOWN
     */
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onSneak(PlayerToggleSneakEvent event) {
        if (!event.isSneaking()) return; // Only trigger on sneak start

        Player player = event.getPlayer();

        if (!player.hasPermission("swagelevators.use")) {
            return;
        }

        Block standingOn = getBlockBelowPlayer(player);

        if (manager.isElevator(standingOn)) {
            manager.teleportDown(player, standingOn.getLocation());
        }
    }

    /**
     * Handle JUMP = teleport UP.
     * Detects when player is moving upward (jumping) while on an elevator.
     */
    @EventHandler(priority = EventPriority.MONITOR, ignoreCancelled = true)
    public void onMove(PlayerMoveEvent event) {
        // Skip if no vertical movement
        if (event.getFrom().getY() == event.getTo().getY()) return;

        // Skip if moving down (not jumping)
        if (event.getTo().getY() < event.getFrom().getY()) return;

        Player player = event.getPlayer();

        if (!player.hasPermission("swagelevators.use")) {
            return;
        }

        // Only trigger if player has upward velocity (jumping)
        if (player.getVelocity().getY() <= 0.05) return;

        Block standingOn = getBlockBelowPlayer(player);

        if (manager.isElevator(standingOn)) {
            manager.teleportUp(player, standingOn.getLocation());
        }
    }

    /**
     * Remove cooldown entry when player quits to prevent map growth over time.
     */
    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        manager.removePlayer(event.getPlayer().getUniqueId());
    }

    /**
     * Get the block directly below the player's feet.
     * Checks 0.1 blocks below to account for floating point precision.
     */
    private Block getBlockBelowPlayer(Player player) {
        return player.getLocation().subtract(0, 0.1, 0).getBlock();
    }
}
