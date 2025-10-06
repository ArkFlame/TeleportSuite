package com.arkflame.teleportsuite.command;

import com.arkflame.teleportsuite.TeleportSuite;
import com.arkflame.teleportsuite.config.Lang;
import com.arkflame.teleportsuite.manager.RequestManager;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TpToggleCommand implements CommandExecutor {
    
    private final RequestManager requestManager;

    public TpToggleCommand(TeleportSuite plugin) {
        this.requestManager = plugin.getRequestManager();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("This command can only be run by a player.");
            return true;
        }

        Player player = (Player) sender;

        if (!player.hasPermission("teleportsuite.tptoggle")) {
            Lang.sendMessage(player, "error-no-permission");
            return true;
        }

        requestManager.toggleTpa(player);
        return true;
    }
}