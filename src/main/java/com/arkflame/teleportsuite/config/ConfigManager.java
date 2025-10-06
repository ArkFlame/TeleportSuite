package com.arkflame.teleportsuite.config;

import com.arkflame.teleportsuite.TeleportSuite;
import org.bukkit.Sound;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

public class ConfigManager {

    private final TeleportSuite plugin;
    private FileConfiguration config;

    // Request Settings
    private int requestTimeout;
    private int requestCooldown;

    // Teleport Settings
    private int teleportWarmup;
    private boolean cancelOnMove;
    private boolean cancelOnDamage;

    // Economy Settings
    private boolean economyEnabled;
    private double tpaCost;
    private double tpahereCost;

    // Sound Settings
    private Sound requestSentSound;
    private Sound requestReceivedSound;
    private Sound teleportSuccessSound;

    public ConfigManager(TeleportSuite plugin) {
        this.plugin = plugin;
        plugin.saveDefaultConfig();
        loadConfig();
    }

    public void reloadConfig() {
        plugin.reloadConfig();
        loadConfig();
    }

    private void loadConfig() {
        this.config = plugin.getConfig();

        requestTimeout = config.getInt("requests.timeout", 60);
        requestCooldown = config.getInt("requests.cooldown", 10);

        teleportWarmup = config.getInt("teleport.warmup", 3);
        cancelOnMove = config.getBoolean("teleport.cancel-on-move", true);
        cancelOnDamage = config.getBoolean("teleport.cancel-on-damage", true);

        economyEnabled = config.getBoolean("economy.enabled", true);
        tpaCost = config.getDouble("economy.tpa-cost", 10.0);
        tpahereCost = config.getDouble("economy.tpahere-cost", 10.0);

        // Load sounds safely
        requestSentSound = getSoundFromString(config.getString("sounds.request-sent", "NOTE_PLING"));
        requestReceivedSound = getSoundFromString(config.getString("sounds.request-received", "ORB_PICKUP"));
        teleportSuccessSound = getSoundFromString(config.getString("sounds.teleport-success", "ENDERMAN_TELEPORT"));
    }

    private Sound getSoundFromString(String soundName) {
        try {
            return Sound.valueOf(soundName.toUpperCase());
        } catch (IllegalArgumentException e) {
            plugin.getLogger().warning("Invalid sound name in config.yml: '" + soundName + "'. Sound disabled.");
            return null;
        }
    }
    
    public void playSound(Player player, Sound sound) {
        if (sound != null && player != null && player.isOnline()) {
            player.playSound(player.getLocation(), sound, 1.0f, 1.0f);
        }
    }

    // Getters
    public int getRequestTimeout() { return requestTimeout; }
    public int getRequestCooldown() { return requestCooldown; }
    public int getTeleportWarmup() { return teleportWarmup; }
    public boolean isCancelOnMove() { return cancelOnMove; }
    public boolean isCancelOnDamage() { return cancelOnDamage; }
    public boolean isEconomyEnabled() { return economyEnabled; }
    public double getTpaCost() { return tpaCost; }
    public double getTpahereCost() { return tpahereCost; }
    public Sound getRequestSentSound() { return requestSentSound; }
    public Sound getRequestReceivedSound() { return requestReceivedSound; }
    public Sound getTeleportSuccessSound() { return teleportSuccessSound; }
}