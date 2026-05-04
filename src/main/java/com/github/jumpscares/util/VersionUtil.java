package com.github.jumpscares.util;

import org.bukkit.Bukkit;

public final class VersionUtil {

    private static int major = -1;
    private static int minor = -1;

    private VersionUtil() {}

    public static void init() {
        String version = Bukkit.getBukkitVersion(); // e.g. "1.21.4-R0.1-SNAPSHOT"
        String[] parts = version.split("-")[0].split("\\.");
        major = Integer.parseInt(parts[1]); // 21
        minor = parts.length > 2 ? Integer.parseInt(parts[2]) : 0; // 4
    }

    public static int getMajor() { return major; }
    public static int getMinor() { return minor; }

    /** Check if server is at least 1.X */
    public static boolean isAtLeast(int maj) { return major >= maj; }

    /** Check if server is at least 1.X.Y */
    public static boolean isAtLeast(int maj, int min) {
        return major > maj || (major == maj && minor >= min);
    }

    /** 1.19+ has warden */
    public static boolean hasWarden() { return isAtLeast(19); }

    /** 1.17+ has candles, glow berries, etc. */
    public static boolean hasModernLighting() { return isAtLeast(17); }
}
