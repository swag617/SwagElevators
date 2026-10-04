package com.swag.elevators;

import com.SwagDev.SwagAPI.api.IConfigMigrationService;
import com.SwagDev.SwagAPI.api.IPrefixService;
import com.swag.elevators.command.ElevatorCommand;
import com.swag.elevators.listeners.DyeListener;
import com.swag.elevators.listeners.ElevatorUseListener;
import com.swag.elevators.listeners.ShulkerBreakListener;
import com.swag.elevators.listeners.ShulkerPlaceListener;
import com.swag.elevators.manager.ElevatorManager;
import org.bukkit.plugin.RegisteredServiceProvider;
import org.bukkit.plugin.ServicesManager;
import org.bukkit.plugin.java.JavaPlugin;

public class SwagElevatorsPlugin extends JavaPlugin {

    private static final String DEFAULT_PREFIX = "[SwagElevators] ";

    private static SwagElevatorsPlugin instance;
    private ElevatorManager elevatorManager;
    private IPrefixService prefixService;

    @Override
    public void onEnable() {
        instance = this;

        // Save default config
        saveDefaultConfig();

        // Resolve optional SwagAPI services (soft dependency — safe no-op if SwagAPI isn't
        // installed or hasn't registered these services yet)
        ServicesManager servicesManager = getServer().getServicesManager();
        RegisteredServiceProvider<IPrefixService> prefixProvider = servicesManager.getRegistration(IPrefixService.class);
        prefixService = (prefixProvider != null) ? prefixProvider.getProvider() : null;

        // Merges any config keys added in a plugin update into an existing on-disk config.yml
        // (saveDefaultConfig() above only ever writes the bundled default once, on first install).
        RegisteredServiceProvider<IConfigMigrationService> cfgMigProvider =
                servicesManager.getRegistration(IConfigMigrationService.class);
        if (cfgMigProvider != null) {
            cfgMigProvider.getProvider().migrate(this);
        }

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

    /**
     * Resolves this plugin's self-identifying chat prefix, honoring any admin
     * override configured via SwagAPI's IPrefixService (global or per-plugin).
     * Falls back to the literal "[SwagElevators] " when SwagAPI is not
     * installed or has no override configured.
     */
    private static final java.util.Map<String, String> MM_TAG_TO_LEGACY = java.util.Map.ofEntries(
            java.util.Map.entry("black", "§0"), java.util.Map.entry("dark_blue", "§1"), java.util.Map.entry("dark_green", "§2"),
            java.util.Map.entry("dark_aqua", "§3"), java.util.Map.entry("dark_red", "§4"), java.util.Map.entry("dark_purple", "§5"),
            java.util.Map.entry("gold", "§6"), java.util.Map.entry("gray", "§7"), java.util.Map.entry("grey", "§7"),
            java.util.Map.entry("dark_gray", "§8"), java.util.Map.entry("dark_grey", "§8"), java.util.Map.entry("blue", "§9"),
            java.util.Map.entry("green", "§a"), java.util.Map.entry("aqua", "§b"), java.util.Map.entry("red", "§c"),
            java.util.Map.entry("light_purple", "§d"), java.util.Map.entry("yellow", "§e"), java.util.Map.entry("white", "§f"),
            java.util.Map.entry("obfuscated", "§k"), java.util.Map.entry("bold", "§l"), java.util.Map.entry("strikethrough", "§m"),
            java.util.Map.entry("underlined", "§n"), java.util.Map.entry("italic", "§o"), java.util.Map.entry("reset", "§r"));

    /**
     * Renders a stored prefix value from SwagAPI's IPrefixService — which may be MiniMessage
     * tags (admin-typed via the web panel), legacy {@code &}/{@code §} codes (this plugin's own
     * fallback constants), or a mix — into a legacy §-coded string safe for this plugin's
     * ChatColor/sendMessage(String) pipeline. This plugin compiles against spigot-api (no
     * adventure-text-minimessage on the classpath, unlike the Paper-API-based Swag plugins), so
     * this is a lightweight regex-only converter rather than a real MiniMessage parse — no tag
     * nesting support, but adequate for a short prefix string that realistically has at most a
     * color tag and maybe one formatting tag. Named colors/formatting map to their legacy §
     * code; {@code <#rrggbb>} hex tags use BungeeChat's ChatColor.of (already on spigot-api's
     * classpath); any other/unrecognized tag is just stripped.
     */
    private static String toLegacyPrefix(String raw) {
        if (raw == null || raw.isEmpty()) return raw;
        String result = org.bukkit.ChatColor.translateAlternateColorCodes('&', raw);

        java.util.regex.Matcher hex = java.util.regex.Pattern.compile("(?i)<#([0-9a-f]{6})>").matcher(result);
        StringBuilder sb = new StringBuilder();
        while (hex.find()) {
            String legacyHex = net.md_5.bungee.api.ChatColor.of("#" + hex.group(1)).toString();
            hex.appendReplacement(sb, java.util.regex.Matcher.quoteReplacement(legacyHex));
        }
        hex.appendTail(sb);
        result = sb.toString();

        java.util.regex.Matcher tag = java.util.regex.Pattern.compile("</?([a-zA-Z_]+)>").matcher(result);
        StringBuilder sb2 = new StringBuilder();
        while (tag.find()) {
            String legacy = MM_TAG_TO_LEGACY.get(tag.group(1).toLowerCase());
            tag.appendReplacement(sb2, legacy != null ? java.util.regex.Matcher.quoteReplacement(legacy) : "");
        }
        tag.appendTail(sb2);
        return sb2.toString();
    }

    public String prefix() {
        return toLegacyPrefix((prefixService != null) ? prefixService.getPrefix("SwagElevators", DEFAULT_PREFIX) : DEFAULT_PREFIX);
    }
}