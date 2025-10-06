package com.arkflame.teleportsuite.command;

import com.arkflame.teleportsuite.TeleportSuite;
import com.arkflame.teleportsuite.config.Lang;
import com.arkflame.teleportsuite.data.TeleportRequest;
import com.arkflame.teleportsuite.manager.RequestManager;
import com.arkflame.teleportsuite.manager.TeleportManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Optional;

public class TpAcceptCommand implements CommandExecutor {

    private final TeleportSuite plugin;
    private final RequestManager requestManager;
    private final TeleportManager teleportManager;

    public TpAcceptCommand(TeleportSuite plugin) {
        this.plugin = plugin;
        this.requestManager = plugin.getRequestManager();
        this.teleportManager = plugin.getTeleportManager();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("This command can only be run by a player.");
            return true;
        }

        Player player = (Player) sender;

        if (!player.hasPermission("teleportsuite.tpaccept")) {
            Lang.sendMessage(player, "error-no-permission");
            return true;
        }

        Optional<TeleportRequest> requestOpt = requestManager.getRequest(player.getUniqueId());

        if (!requestOpt.isPresent()) {
            Lang.sendMessage(player, "error-no-pending-request");
            return true;
        }

        TeleportRequest request = requestOpt.get();
        Player senderOfRequest = request.getSender();
        
        if (senderOfRequest == null || !senderOfRequest.isOnline()) {
            Lang.sendMessage(player, "error-player-offline");
            requestManager.removeRequest(player.getUniqueId());
            return true;
        }

        Lang.sendMessage(player, "request-accepted-target", "player", senderOfRequest.getName());
        Lang.sendMessage(senderOfRequest, "request-accepted-sender", "player", player.getName());

        requestManager.removeRequest(player.getUniqueId());

        // Initiate the teleport
        if (request.getType() == com.arkflame.teleportsuite.data.RequestType.TPA) {
            teleportManager.teleport(senderOfRequest, player); // Sender goes to target
        } else {
            teleportManager.teleport(player, senderOfRequest); // Target goes to sender
        }

        return true;
    }
}