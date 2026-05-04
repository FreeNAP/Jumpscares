package com.github.jumpscares.util;

import org.bukkit.Particle;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.HashMap;
import java.util.Map;

/**
 * Handles version compatibility for PotionEffectType, Particle, etc.
 * Names changed across versions (e.g. SLOW -> MINING_FATIGUE, etc.)
 */
public final class CompatUtil {

    private static final Map<String, PotionEffectType> POTION_CACHE = new HashMap<>();
    private static final Map<String, Particle> PARTICLE_CACHE = new HashMap<>();

    private CompatUtil() {}

    public static void init() {
        for (PotionEffectType t : PotionEffectType.values()) {
            if (t != null) POTION_CACHE.put(t.getName().toUpperCase(), t);
        }
        for (Particle p : Particle.values()) {
            PARTICLE_CACHE.put(p.name().toUpperCase(), p);
        }
    }

    public static PotionEffectType potion(String... names) {
        for (String name : names) {
            PotionEffectType t = POTION_CACHE.get(name.toUpperCase());
            if (t != null) return t;
            // Try by key
            try {
                t = PotionEffectType.getByName(name);
                if (t != null) return t;
            } catch (Exception ignored) {}
        }
        return null;
    }

    public static void addPotion(Player player, int duration, int amplifier, String... names) {
        PotionEffectType type = potion(names);
        if (type != null) {
            player.addPotionEffect(new PotionEffect(type, duration, amplifier, false, false));
        }
    }

    public static void removePotion(Player player, String... names) {
        PotionEffectType type = potion(names);
        if (type != null) {
            player.removePotionEffect(type);
        }
    }

    public static Particle particle(String... names) {
        for (String name : names) {
            Particle p = PARTICLE_CACHE.get(name.toUpperCase());
            if (p != null) return p;
        }
        return null;
    }

    public static void spawnParticle(Player player, int count, double dx, double dy, double dz, String... names) {
        Particle p = particle(names);
        if (p != null) {
            player.getWorld().spawnParticle(p, player.getLocation(), count, dx, dy, dz, 0.01);
        }
    }
}
