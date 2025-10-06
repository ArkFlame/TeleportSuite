package com.arkflame.teleportsuite.data;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import java.util.UUID;

public class TeleportRequest {
    private final UUID senderUUID;
    private final UUID targetUUID;
    private final RequestType type;
    private final long timestamp;

    public TeleportRequest(Player sender, Player target, RequestType type) {
        this.senderUUID = sender.getUniqueId();
        this.targetUUID = target.getUniqueId();
        this.type = type;
        this.timestamp = System.currentTimeMillis();
    }

    public UUID getSenderUUID() {
        return senderUUID;
    }

    public UUID getTargetUUID() {
        return targetUUID;
    }

    public Player getSender() {
        return Bukkit.getPlayer(senderUUID);
    }

    public Player getTarget() {
        return Bukkit.getPlayer(targetUUID);
    }
    
    public RequestType getType() {
        return type;
    }

    /**
     * Checks if this request has expired based on a given timeout.
     * @param timeoutSeconds The number of seconds the request is valid for.
     * @return True if the request has expired, false otherwise.
     */
    public boolean isExpired(int timeoutSeconds) {
        return System.currentTimeMillis() > timestamp + (timeoutSeconds * 1000L);
    }
}