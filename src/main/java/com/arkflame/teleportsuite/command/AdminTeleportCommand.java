package com.arkflame.teleportsuite.command;

import com.arkflame.teleportsuite.TeleportSuite;
import com.arkflame.teleportsuite.config.Lang;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class AdminTeleportCommand implements CommandExecutor {

    public AdminTeleportCommand(TeleportSuite plugin) {
        // No dependencies needed as this is a simple, direct command
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (label.equalsIgnoreCase("tp")) {
            return handleTeleport(sender, args);
        } else if (label.equalsIgnoreCase("tphere")) {
            return handleTeleportHere(sender, args);
        }
        return false;
    }

    private boolean handleTeleport(CommandSender sender, String[] args) {
        if (!sender.hasPermission("teleportsuite.admin.tp")) {
            Lang.sendMessage(sender, "error-no-permission");
            return true;
        }

        if (args.length == 1) { // /tp <target>
            if (!(sender instanceof Player)) {
                sender.sendMessage("Usage: /tp <player> <target>");
                return true;
            }
            Player player = (Player) sender;
            Player target = Bukkit.getPlayer(args[0]);
            if (target == null) {
                Lang.sendMessage(sender, "error-player-offline");
                return true;
            }
            player.teleport(target.getLocation());
            Lang.sendMessage(sender, "admin-tp-self", "player", target.getName());
            return true;
        } else if (args.length == 2) { // /tp <player1> <player2>
            Player player1 = Bukkit.getPlayer(args[0]);
            Player player2 = Bukkit.getPlayer(args[1]);
            if (player1 == null || player2 == null) {
                Lang.sendMessage(sender, "error-player-offline");
                return true;
            }
            player1.teleport(player2.getLocation());
            Lang.sendMessage(sender, "admin-tp-other", "player1", player1.getName(), "player2", player2.getName());
            return true;
        }

        sender.sendMessage(Lang.getMessage(sender, "prefix") + "Usage: /tp <player> [target]");
        return true;
    }

    private boolean handleTeleportHere(CommandSender sender, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("This command must be run by a player.");
            return true;
        }
        
        if (!sender.hasPermission("teleportsuite.admin.tphere")) {
            Lang.sendMessage(sender, "error-no-permission");
            return true;
        }

        if (args.length != 1) {
            sender.sendMessage(Lang.getMessage(sender, "prefix") + "Usage: /tphere <player>");
            return true;
        }

        Player target = Bukkit.getPlayer(args[0]);
        if (target == null) {
            Lang.sendMessage(sender, "error-player-offline");
            return true;
        }

        target.teleport(((Player) sender).getLocation());
        Lang.sendMessage(sender, "admin-tphere", "player", target.getName());
        return true;
    }
}