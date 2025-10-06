package com.arkflame.teleportsuite.listener;

import com.arkflame.teleportsuite.TeleportSuite;
import com.arkflame.teleportsuite.config.Lang;
import com.arkflame.teleportsuite.manager.RequestManager;
import com.arkflame.teleportsuite.manager.TeleportManager;
import com.arkflame.teleportsuite.util.PlayerLocaleUtil;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

public class PlayerListener implements Listener {

    private final TeleportSuite plugin;
    private final RequestManager requestManager;
    private final TeleportManager teleportManager;

    public PlayerListener(TeleportSuite plugin) {
        this.plugin = plugin;
        this.requestManager = plugin.getRequestManager();
        this.teleportManager = plugin.getTeleportManager();
    }

    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerJoin(PlayerJoinEvent event) {
        Lang.setPlayerLocale(event.getPlayer());
    }
    
    @EventHandler(priority = EventPriority.MONITOR)
    public void onPlayerQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        requestManager.clearData(player);
        teleportManager.cancelTeleport(player.getUniqueId());
        PlayerLocaleUtil.clearCache(player);
        Lang.removePlayerLocale(player);
    }
    
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onPlayerDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player)) {
            return;
        }

        Player player = (Player) event.getEntity();

        if (plugin.getConfigManager().isCancelOnDamage() && teleportManager.isWarmingUp(player.getUniqueId())) {
            teleportManager.cancelTeleport(player.getUniqueId());
            Lang.sendMessage(player, "teleport-cancelled");
        }
    }
}