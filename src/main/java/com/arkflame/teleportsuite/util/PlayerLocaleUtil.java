package com.arkflame.teleportsuite.util;

import org.bukkit.entity.Player;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class PlayerLocaleUtil {
    private static final Map<UUID, String> localeCache = new ConcurrentHashMap<>();
    private enum DetectionState { PENDING, MODERN_API, LEGACY_FIELD }
    private static volatile DetectionState state = DetectionState.PENDING;
    private static Method getLocaleMethod, getHandleMethod;
    private static Field localeField;

    private PlayerLocaleUtil() {}

    public static String getLocale(Player player) {
        if (player == null) return "en_US";
        return localeCache.computeIfAbsent(player.getUniqueId(), uuid -> resolveLocale(player));
    }

    public static String getShortCode(Player player) {
        return getLocale(player).split("_")[0].toLowerCase();
    }

    public static void clearCache(Player player) {
        if (player != null) localeCache.remove(player.getUniqueId());
    }

    private static String resolveLocale(Player player) {
        if (state == DetectionState.PENDING) detectMethod(player);
        try {
            if (state == DetectionState.MODERN_API) {
                return (String) getLocaleMethod.invoke(player);
            }
            if (state == DetectionState.LEGACY_FIELD && getHandleMethod != null && localeField != null) {
                Object entityPlayer = getHandleMethod.invoke(player);
                return (String) localeField.get(entityPlayer);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return "en_US";
    }

    private static synchronized void detectMethod(Player player) {
        if (state != DetectionState.PENDING) return;
        try {
            getLocaleMethod = player.getClass().getMethod("getLocale");
            state = DetectionState.MODERN_API;
            return;
        } catch (NoSuchMethodException e) {
            // Expected on older versions
        }
        try {
            getHandleMethod = player.getClass().getMethod("getHandle");
            Object entityPlayer = getHandleMethod.invoke(player);
            localeField = entityPlayer.getClass().getField("locale");
            state = DetectionState.LEGACY_FIELD;
        } catch (Exception e) {
            System.err.println("[TeleportSuite] FATAL: Could not find any method to get player locale.");
            state = DetectionState.LEGACY_FIELD; // Prevent re-running
        }
    }
}