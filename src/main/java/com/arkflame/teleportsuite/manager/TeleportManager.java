package com.arkflame.teleportsuite.manager;

import com.arkflame.teleportsuite.TeleportSuite;
import com.arkflame.teleportsuite.config.Lang;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.scheduler.BukkitTask;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class TeleportManager {

    private final TeleportSuite plugin;
    private final Map<UUID, BukkitTask> warmups = new HashMap<>();

    public TeleportManager(TeleportSuite plugin) {
        this.plugin = plugin;
    }

    public void teleport(Player playerToTeleport, Player destinationPlayer) {
        int warmupTime = playerToTeleport.hasPermission("teleportsuite.bypass.warmup") 
                         ? 0 
                         : plugin.getConfigManager().getTeleportWarmup();

        if (warmupTime <= 0) {
            // Instant teleport
            playerToTeleport.teleport(destinationPlayer.getLocation());
            Lang.sendMessage(playerToTeleport, "teleport-success");
            plugin.getConfigManager().playSound(playerToTeleport, plugin.getConfigManager().getTeleportSuccessSound());
            return;
        }

        // Warmup teleport
        Lang.sendMessage(playerToTeleport, "teleporting", "time", String.valueOf(warmupTime));
        
        final Location startLocation = playerToTeleport.getLocation();
        UUID playerUUID = playerToTeleport.getUniqueId();

        BukkitTask task = new BukkitRunnable() {
            @Override
            public void run() {
                Player onlinePlayer = plugin.getServer().getPlayer(playerUUID);
                if (onlinePlayer == null || !onlinePlayer.isOnline()) {
                    cancelTeleport(playerUUID);
                    return;
                }

                if (plugin.getConfigManager().isCancelOnMove() &&
                    (startLocation.getBlockX() != onlinePlayer.getLocation().getBlockX() || 
                     startLocation.getBlockZ() != onlinePlayer.getLocation().getBlockZ())) {
                    Lang.sendMessage(onlinePlayer, "teleport-cancelled");
                    cancelTeleport(playerUUID);
                    return;
                }
                
                // Destination might have logged off, check before teleporting
                if (destinationPlayer == null || !destinationPlayer.isOnline()) {
                     Lang.sendMessage(onlinePlayer, "teleport-cancelled");
                     cancelTeleport(playerUUID);
                     return;
                }

                onlinePlayer.teleport(destinationPlayer.getLocation());
                Lang.sendMessage(onlinePlayer, "teleport-success");
                plugin.getConfigManager().playSound(onlinePlayer, plugin.getConfigManager().getTeleportSuccessSound());
                warmups.remove(playerUUID);
                this.cancel();
            }
        }.runTaskLater(plugin, warmupTime * 20L);

        warmups.put(playerUUID, task);
    }
    
    public void cancelTeleport(UUID playerUUID) {
        if (warmups.containsKey(playerUUID)) {
            warmups.get(playerUUID).cancel();
            warmups.remove(playerUUID);
        }
    }
    
    public boolean isWarmingUp(UUID playerUUID) {
        return warmups.containsKey(playerUUID);
    }
}