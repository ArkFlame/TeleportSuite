package com.arkflame.teleportsuite.config;

import com.arkflame.teleportsuite.TeleportSuite;
import com.arkflame.teleportsuite.util.ChatColors;
import com.arkflame.teleportsuite.util.PlayerLocaleUtil;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.ComponentBuilder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;

import java.io.File;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class Lang {
    private static final Map<String, FileConfiguration> langConfigs = new HashMap<>();
    private static final Map<UUID, String> playerLocales = new ConcurrentHashMap<>();
    private static String defaultLang = "en";

    public static void load(TeleportSuite plugin) {
        langConfigs.clear();
        File langFolder = new File(plugin.getDataFolder(), "lang");
        if (!langFolder.exists()) {
            langFolder.mkdirs();
            plugin.saveResource("lang/en.yml", false);
            plugin.saveResource("lang/es.yml", false);
        }

        File[] langFiles = langFolder.listFiles((dir, name) -> name.endsWith(".yml"));
        if (langFiles != null) {
            for (File file : langFiles) {
                langConfigs.put(file.getName().replace(".yml", ""), YamlConfiguration.loadConfiguration(file));
            }
        }
    }

    public static void setPlayerLocale(Player player) {
        String locale = PlayerLocaleUtil.getShortCode(player);
        playerLocales.put(player.getUniqueId(), langConfigs.containsKey(locale) ? locale : defaultLang);
    }

    public static void removePlayerLocale(Player player) {
        playerLocales.remove(player.getUniqueId());
    }
    
    private static String getLocale(CommandSender sender) {
        if (sender instanceof Player) {
            return playerLocales.getOrDefault(((Player) sender).getUniqueId(), defaultLang);
        }
        return defaultLang;
    }

    public static String getMessage(CommandSender sender, String key, String... replacements) {
        FileConfiguration config = langConfigs.getOrDefault(getLocale(sender), langConfigs.get(defaultLang));
        String message = config.getString(key, "Missing message: " + key);

        for (int i = 0; i < replacements.length; i += 2) {
            message = message.replace("{" + replacements[i] + "}", replacements[i + 1]);
        }
        
        return ChatColors.color(config.getString("prefix", "") + message);
    }
    
    public static void sendMessage(CommandSender sender, String key, String... replacements) {
        sender.sendMessage(getMessage(sender, key, replacements));
    }
    
    public static void sendClickableRequestMessage(Player target, String messageKey, String senderName) {
        String locale = getLocale(target);
        FileConfiguration config = langConfigs.getOrDefault(locale, langConfigs.get(defaultLang));
        
        String mainMessage = getMessage(target, messageKey, "player", senderName, "time", String.valueOf(TeleportSuite.getInstance().getConfigManager().getRequestTimeout()));
        String acceptText = ChatColors.color(config.getString("clickable-accept"));
        String denyText = ChatColors.color(config.getString("clickable-deny"));

        TextComponent messageComponent = new TextComponent(mainMessage + " ");
        
        TextComponent acceptComponent = new TextComponent(acceptText);
        acceptComponent.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/tpaccept " + senderName));
        acceptComponent.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder(ChatColors.color("&aClick to accept")).create()));

        TextComponent denyComponent = new TextComponent(denyText);
        denyComponent.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/tpdeny " + senderName));
        denyComponent.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ComponentBuilder(ChatColors.color("&cClick to deny")).create()));
        
        messageComponent.addExtra(acceptComponent);
        messageComponent.addExtra(" ");
        messageComponent.addExtra(denyComponent);
        
        target.spigot().sendMessage(messageComponent);
    }
}