package com.github.jumpscares.util;

import org.bukkit.Location;
import org.bukkit.Sound;
import org.bukkit.entity.Player;

import java.util.HashMap;
import java.util.Map;

public final class SoundUtil {

    private static final Map<String, Sound> SOUND_CACHE = new HashMap<>();
    private static boolean initialized = false;
    // Custom resource pack sound namespace
    private static final String NAMESPACE = "jumpscares";

    private SoundUtil() {}

    public static void init() {
        if (initialized) return;
        for (Sound s : Sound.values()) {
            SOUND_CACHE.put(s.name().toUpperCase(), s);
        }
        initialized = true;
    }

    public static Sound resolve(String... names) {
        for (String name : names) {
            Sound s = SOUND_CACHE.get(name.toUpperCase());
            if (s != null) return s;
        }
        return null;
    }

    /**
     * Play a custom resource pack sound (jumpscares:soundname)
     */
    public static void playCustom(Player player, String soundName, float volume, float pitch) {
        player.playSound(player.getLocation(), NAMESPACE + ":" + soundName, volume, pitch);
    }

    /**
     * Play a custom resource pack sound with fallback to vanilla
     */
    public static void playCustomOrVanilla(Player player, String customName, float volume, float pitch, String... vanillaFallbacks) {
        // Always play custom sound (will be silent if player doesn't have resourcepack)
        player.playSound(player.getLocation(), NAMESPACE + ":" + customName, volume, pitch);
        // Also play vanilla fallback for players without resourcepack
        Sound s = resolve(vanillaFallbacks);
        if (s != null) {
            player.playSound(player.getLocation(), s, volume * 0.5f, pitch);
        }
    }

    public static void play(Player player, float volume, float pitch, String... names) {
        Sound s = resolve(names);
        if (s != null) {
            player.playSound(player.getLocation(), s, volume, pitch);
        }
    }

    public static void playAt(Location loc, float volume, float pitch, String... names) {
        Sound s = resolve(names);
        if (s != null) {
            loc.getWorld().playSound(loc, s, volume, pitch);
        }
    }

    // Common scary sounds with custom resource pack sounds + vanilla fallbacks
    public static void playScaryAmbient(Player p, float vol) {
        playCustom(p, "dark_ambient", vol, 1.0f);
        play(p, vol * 0.4f, 0.5f,
                "AMBIENT_CAVE", "BLOCK_CAVE_VINES_AMBIENT", "AMBIENT_BASALT_DELTAS_MOOD");
    }

    public static void playGhastScream(Player p, float vol) {
        playCustom(p, "screamer", vol, 1.0f);
        play(p, vol * 0.5f, 0.5f,
                "ENTITY_GHAST_SCREAM", "GHAST_SCREAM");
    }

    public static void playEndermanScream(Player p, float vol) {
        playCustom(p, "scare1", vol, 1.0f);
        play(p, vol * 0.5f, 0.5f,
                "ENTITY_ENDERMAN_SCREAM", "ENDERMAN_SCREAM");
    }

    public static void playWolfHowl(Player p, float vol) {
        play(p, vol, 0.5f,
                "ENTITY_WOLF_HOWL", "WOLF_HOWL");
    }

    public static void playWitherSpawn(Player p, float vol) {
        play(p, vol, 0.8f,
                "ENTITY_WITHER_SPAWN", "WITHER_SPAWN");
    }

    public static void playElderGuardianCurse(Player p) {
        play(p, 1.0f, 1.0f,
                "ENTITY_ELDER_GUARDIAN_CURSE", "MOB_ELDERGUARDIAN_CURSE");
    }

    public static void playExplosion(Player p, float vol) {
        play(p, vol, 1.0f,
                "ENTITY_GENERIC_EXPLODE", "EXPLODE");
    }

    public static void playCreeper(Player p) {
        play(p, 1.0f, 1.0f,
                "ENTITY_CREEPER_PRIMED", "CREEPER_HISS", "FUSE");
    }

    public static void playIronGolemWalk(Player p, float vol) {
        play(p, vol, 0.6f,
                "ENTITY_IRON_GOLEM_STEP", "IRONGOLEM_WALK");
    }

    public static void playSkeletonStep(Player p, float vol) {
        play(p, vol, 1.0f,
                "ENTITY_SKELETON_STEP", "SKELETON_WALK");
    }

    public static void playDoorOpen(Location loc) {
        Sound s = resolve("BLOCK_WOODEN_DOOR_OPEN", "DOOR_OPEN");
        if (s != null) loc.getWorld().playSound(loc, s, 1.0f, 1.0f);
    }

    public static void playDoorClose(Location loc) {
        Sound s = resolve("BLOCK_WOODEN_DOOR_CLOSE", "DOOR_CLOSE");
        if (s != null) loc.getWorld().playSound(loc, s, 1.0f, 1.0f);
    }

    public static void playGlassBreak(Location loc) {
        Sound s = resolve("BLOCK_GLASS_BREAK", "GLASS");
        if (s != null) loc.getWorld().playSound(loc, s, 1.0f, 1.0f);
    }

    public static void playWardenEmerge(Player p, float vol) {
        playCustom(p, "warden_roar", vol, 1.0f);
        play(p, vol * 0.5f, 0.8f,
                "ENTITY_WARDEN_EMERGE", "ENTITY_WARDEN_ROAR",
                "ENTITY_WITHER_SPAWN", "WITHER_SPAWN");
    }

    public static void playWardenHeartbeat(Player p, float vol) {
        playCustom(p, "heartbeat", vol, 1.0f);
        play(p, vol * 0.4f, 1.0f,
                "ENTITY_WARDEN_HEARTBEAT",
                "ENTITY_WARDEN_AMBIENT", "AMBIENT_CAVE");
    }
}
