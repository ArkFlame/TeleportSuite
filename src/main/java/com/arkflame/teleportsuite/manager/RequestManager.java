package com.arkflame.teleportsuite.manager;

import com.arkflame.teleportsuite.TeleportSuite;
import com.arkflame.teleportsuite.config.Lang;
import com.arkflame.teleportsuite.data.TeleportRequest;
import com.arkflame.teleportsuite.data.RequestType;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class RequestManager {
    private final TeleportSuite plugin;
    // Maps Target UUID -> TeleportRequest
    private final Map<UUID, TeleportRequest> pendingRequests = new ConcurrentHashMap<>();
    // Stores players who have TPA disabled
    private final Set<UUID> tpaDisabled = ConcurrentHashMap.newKeySet();
    // Maps Sender UUID -> Timestamp of last request
    private final Map<UUID, Long> requestCooldowns = new ConcurrentHashMap<>();

    public RequestManager(TeleportSuite plugin) {
        this.plugin = plugin;
        startExpirationTask();
    }

    public void createRequest(Player sender, Player target, RequestType type) {
        // Remove any old request the target may have from someone else
        pendingRequests.remove(target.getUniqueId());

        TeleportRequest request = new TeleportRequest(sender, target, type);
        pendingRequests.put(target.getUniqueId(), request);
        
        setRequestCooldown(sender);

        // Send messages and play sounds
        if (type == RequestType.TPA) {
            Lang.sendMessage(sender, "request-sent-tpa", "player", target.getName());
            Lang.sendClickableRequestMessage(target, "request-received-tpa", sender.getName());
        } else {
            Lang.sendMessage(sender, "request-sent-tpahere", "player", target.getName());
            Lang.sendClickableRequestMessage(target, "request-received-tpahere", sender.getName());
        }
        
        plugin.getConfigManager().playSound(sender, plugin.getConfigManager().getRequestSentSound());
        plugin.getConfigManager().playSound(target, plugin.getConfigManager().getRequestReceivedSound());
    }

    public Optional<TeleportRequest> getRequest(UUID targetUUID) {
        return Optional.ofNullable(pendingRequests.get(targetUUID));
    }

    public void removeRequest(UUID targetUUID) {
        pendingRequests.remove(targetUUID);
    }
    
    public boolean isTpaDisabled(Player player) {
        return tpaDisabled.contains(player.getUniqueId());
    }
    
    public void toggleTpa(Player player) {
        if (tpaDisabled.contains(player.getUniqueId())) {
            tpaDisabled.remove(player.getUniqueId());
            Lang.sendMessage(player, "tptoggle-disabled");
        } else {
            tpaDisabled.add(player.getUniqueId());
            Lang.sendMessage(player, "tptoggle-enabled");
        }
    }

    public boolean isOnCooldown(Player sender) {
        if (sender.hasPermission("teleportsuite.bypass.cooldown")) {
            return false;
        }
        if (!requestCooldowns.containsKey(sender.getUniqueId())) {
            return false;
        }
        long timeLeft = (requestCooldowns.get(sender.getUniqueId()) - System.currentTimeMillis()) / 1000;
        return timeLeft > 0;
    }

    public long getCooldownTimeLeft(Player sender) {
        if (!requestCooldowns.containsKey(sender.getUniqueId())) {
            return 0;
        }
        return Math.max(0, (requestCooldowns.get(sender.getUniqueId()) - System.currentTimeMillis()) / 1000);
    }

    private void setRequestCooldown(Player sender) {
        int cooldown = plugin.getConfigManager().getRequestCooldown();
        if (cooldown > 0) {
            requestCooldowns.put(sender.getUniqueId(), System.currentTimeMillis() + (cooldown * 1000L));
        }
    }
    
    public void clearData(Player player) {
        // Clear any request targeting the player who left
        removeRequest(player.getUniqueId());
        // No need to clear requests sent BY the player, as they will expire or become invalid
        // since the sender is offline.
    }

    private void startExpirationTask() {
        new BukkitRunnable() {
            @Override
            public void run() {
                int timeout = plugin.getConfigManager().getRequestTimeout();
                Iterator<Map.Entry<UUID, TeleportRequest>> iterator = pendingRequests.entrySet().iterator();
                
                while (iterator.hasNext()) {
                    TeleportRequest request = iterator.next().getValue();
                    if (request.isExpired(timeout)) {
                        Player sender = request.getSender();
                        Player target = request.getTarget();
                        
                        if (sender != null && sender.isOnline()) {
                            Lang.sendMessage(sender, "request-expired-sender", "player", target != null ? target.getName() : "player");
                        }
                        if (target != null && target.isOnline()) {
                             Lang.sendMessage(target, "request-expired-target", "player", sender != null ? sender.getName() : "player");
                        }
                        
                        iterator.remove();
                    }
                }
            }
        }.runTaskTimerAsynchronously(plugin, 20L * 5, 20L * 5); // Check every 5 seconds
    }
}