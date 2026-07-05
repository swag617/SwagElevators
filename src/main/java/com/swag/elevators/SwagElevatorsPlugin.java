package com.swag.elevators;

import com.swag.elevators.command.ElevatorCommand;
import com.swag.elevators.listeners.DyeListener;
import com.swag.elevators.listeners.ElevatorUseListener;
import com.swag.elevators.listeners.ShulkerBreakListener;
import com.swag.elevators.listeners.ShulkerPlaceListener;
import com.swag.elevators.manager.ElevatorManager;
import org.bukkit.plugin.java.JavaPlugin;

public class SwagElevatorsPlugin extends JavaPlugin {

    private static SwagElevatorsPlugin instance;
    private ElevatorManager elevatorManager;

    @Override
    public void onEnable() {
        instance = this;

        // Save default config
        saveDefaultConfig();

        // Initialize manager
        elevatorManager = new ElevatorManager(this);

        // Register command
        ElevatorCommand commandHandler = new ElevatorCommand(this);
        getCommand("elevators").setExecutor(commandHandler);
        getCommand("elevators").setTabCompleter(commandHandler);

        // Register listeners
        getServer().getPluginManager().registerEvents(new ShulkerPlaceListener(this), this);
        getServer().getPluginManager().registerEvents(new ElevatorUseListener(this), this);
        getServer().getPluginManager().registerEvents(new ShulkerBreakListener(this), this);
        // MigrationListener REMOVED - migration happens in ElevatorManager.isElevator() instead
        // This prevents storage shulkers from being migrated when right-clicked
        getServer().getPluginManager().registerEvents(new DyeListener(this), this);

        getLogger().info("SwagElevators enabled! Shift to go down, jump to go up.");
        getLogger().info("Old Elevators plugin blocks will be automatically migrated on use.");
    }

    @Override
    public void onDisable() {
        // Cleanup cooldowns on shutdown
        if (elevatorManager != null) {
            elevatorManager.cleanup();
        }

        getLogger().info("SwagElevators disabled!");
    }

    public static SwagElevatorsPlugin getInstance() {
        return instance;
    }

    public ElevatorManager getElevatorManager() {
        return elevatorManager;
    }
}