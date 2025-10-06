package com.arkflame.teleportsuite.command;

import com.arkflame.teleportsuite.TeleportSuite;
import com.arkflame.teleportsuite.config.Lang;
import com.arkflame.teleportsuite.data.RequestType;
import com.arkflame.teleportsuite.manager.RequestManager;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TpaHereCommand implements CommandExecutor {

    private final TeleportSuite plugin;
    private final RequestManager requestManager;

    public TpaHereCommand(TeleportSuite plugin) {
        this.plugin = plugin;
        this.requestManager = plugin.getRequestManager();
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage("This command can only be run by a player.");
            return true;
        }

        Player player = (Player) sender;

        if (!player.hasPermission("teleportsuite.tpahere")) {
            Lang.sendMessage(player, "error-no-permission");
            return true;
        }

        if (args.length == 0) {
            player.sendMessage(Lang.getMessage(player, "prefix") + "Usage: /tpahere <player>");
            return true;
        }

        Player target = Bukkit.getPlayer(args[0]);

        if (target == null || !target.isOnline()) {
            Lang.sendMessage(player, "error-player-offline");
            return true;
        }

        if (player.equals(target)) {
            Lang.sendMessage(player, "error-self-teleport");
            return true;
        }
        
        if (requestManager.isTpaDisabled(target)) {
            Lang.sendMessage(player, "error-target-disabled");
            return true;
        }
        
        if (requestManager.isOnCooldown(player)) {
            Lang.sendMessage(player, "error-cooldown", "time", String.valueOf(requestManager.getCooldownTimeLeft(player)));
            return true;
        }

        // Economy Check
        double cost = plugin.getConfigManager().getTpahereCost();
        if (plugin.getConfigManager().isEconomyEnabled() && cost > 0 && !player.hasPermission("teleportsuite.bypass.cost")) {
            if (!plugin.getVaultHook().hasEnough(player, cost)) {
                Lang.sendMessage(player, "error-not-enough-money", "cost", String.valueOf(cost));
                return true;
            }
            plugin.getVaultHook().withdraw(player, cost);
        }

        requestManager.createRequest(player, target, RequestType.TPA_HERE);
        return true;
    }
}