package com.arkflame.teleportsuite.command;

import com.arkflame.teleportsuite.TeleportSuite;
import com.arkflame.teleportsuite.config.Lang;
import com.arkflame.teleportsuite.data.TeleportRequest;
import com.arkflame.teleportsuite.manager.RequestManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Optional;

public class TpDenyCommand implements CommandExecutor {

    private final RequestManager requestManager;

    public TpDenyCommand(TeleportSuite plugin) {
        this.requestManager = plugin.getRequestManager();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("This command can only be run by a player.");
            return true;
        }

        Player player = (Player) sender;

        if (!player.hasPermission("teleportsuite.tpdeny")) {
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

        if (senderOfRequest != null && senderOfRequest.isOnline()) {
            Lang.sendMessage(senderOfRequest, "request-denied-sender", "player", player.getName());
        }

        Lang.sendMessage(player, "request-denied-target", "player", senderOfRequest != null ? senderOfRequest.getName() : "player");
        
        requestManager.removeRequest(player.getUniqueId());

        return true;
    }
}