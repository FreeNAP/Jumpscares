package com.github.jumpscares.util;

import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;

public final class MsgUtil {

    private static FileConfiguration config;

    private MsgUtil() {}

    public static void init(FileConfiguration cfg) {
        config = cfg;
    }

    public static String color(String text) {
        return ChatColor.translateAlternateColorCodes('&', text);
    }

    public static String get(String key) {
        String msg = config.getString("messages." + key, key);
        return color(msg);
    }

    public static String get(String key, String player, String screamer) {
        return get(key).replace("%p", player).replace("%s", screamer);
    }

    public static void send(CommandSender sender, String key) {
        sender.sendMessage(get(key));
    }

    public static void send(CommandSender sender, String key, String player, String screamer) {
        sender.sendMessage(get(key, player, screamer));
    }
}
