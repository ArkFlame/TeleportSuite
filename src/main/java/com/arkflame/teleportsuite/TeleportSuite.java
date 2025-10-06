package com.arkflame.teleportsuite;

import com.arkflame.teleportsuite.command.*;
import com.arkflame.teleportsuite.config.ConfigManager;
import com.arkflame.teleportsuite.config.Lang;
import com.arkflame.teleportsuite.hook.PAPIHook;
import com.arkflame.teleportsuite.hook.VaultHook;
import com.arkflame.teleportsuite.listener.PlayerListener;
import com.arkflame.teleportsuite.manager.RequestManager;
import com.arkflame.teleportsuite.manager.TeleportManager;
import org.bukkit.plugin.java.JavaPlugin;

public final class TeleportSuite extends JavaPlugin {

    private static TeleportSuite instance;
    
    private ConfigManager configManager;
    private RequestManager requestManager;
    private TeleportManager teleportManager;
    private VaultHook vaultHook;
    private PAPIHook papiHook;
    
    @Override
    public void onEnable() {
        instance = this;

        // Initialize Config and Language files
        this.configManager = new ConfigManager(this);
        Lang.load(this);

        // Initialize Managers
        this.requestManager = new RequestManager(this);
        this.teleportManager = new TeleportManager(this);

        // Register Commands
        getCommand("tpa").setExecutor(new TpaCommand(this));
        getCommand("tpahere").setExecutor(new TpaHereCommand(this));
        getCommand("tpaccept").setExecutor(new TpAcceptCommand(this));
        getCommand("tpdeny").setExecutor(new TpDenyCommand(this));
        getCommand("tptoggle").setExecutor(new TpToggleCommand(this));
        
        AdminTeleportCommand adminCommands = new AdminTeleportCommand(this);
        getCommand("tp").setExecutor(adminCommands);
        getCommand("tphere").setExecutor(adminCommands);
        // Add reload command in a separate class later if needed

        // Register Listeners
        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);

        // Setup Hooks
        this.vaultHook = new VaultHook();
        if (vaultHook.setupEconomy()) {
            getLogger().info("Successfully hooked into Vault.");
        } else {
            getLogger().warning("Vault not found. Economy features will be disabled.");
        }

        if (getServer().getPluginManager().isPluginEnabled("PlaceholderAPI")) {
            this.papiHook = new PAPIHook(this);
            papiHook.register();
            getLogger().info("Successfully hooked into PlaceholderAPI.");
        }
        
        getLogger().info("TeleportSuite has been enabled!");
    }

    @Override
    public void onDisable() {
        if(papiHook != null) {
            papiHook.unregister();
        }
        getLogger().info("TeleportSuite has been disabled.");
    }

    public void reload() {
        configManager.reloadConfig();
        Lang.load(this);
    }
    
    public static TeleportSuite getInstance() {
        return instance;
    }
    
    public ConfigManager getConfigManager() { return configManager; }
    public RequestManager getRequestManager() { return requestManager; }
    public TeleportManager getTeleportManager() { return teleportManager; }
    public VaultHook getVaultHook() { return vaultHook; }
}