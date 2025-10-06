package com.arkflame.teleportsuite.hook;

import com.arkflame.teleportsuite.TeleportSuite;
import me.clip.placeholderapi.expansion.PlaceholderExpansion;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class PAPIHook extends PlaceholderExpansion {

    private final TeleportSuite plugin;

    public PAPIHook(TeleportSuite plugin) {
        this.plugin = plugin;
    }

    @Override
    public @NotNull String getIdentifier() {
        return "teleportsuite";
    }

    @Override
    public @NotNull String getAuthor() {
        return "ArkFlame Development";
    }

    @Override
    public @NotNull String getVersion() {
        return plugin.getDescription().getVersion();
    }

    @Override
    public boolean persist() {
        return true;
    }

    @Override
    public String onPlaceholderRequest(Player player, @NotNull String identifier) {
        if (player == null) {
            return "";
        }

        if (identifier.equalsIgnoreCase("toggled")) {
            // This is a fast, synchronous check of a Set, which is safe for PAPI.
            boolean isDisabled = plugin.getRequestManager().isTpaDisabled(player);
            return isDisabled ? "enabled" : "disabled";
        }

        return null;
    }
}