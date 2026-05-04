package com.github.jumpscares;

import com.github.jumpscares.util.MsgUtil;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

public class ScreamerManager {

    private final JavaPlugin plugin;
    private final Map<ScreamerType, Screamer> screamers = new EnumMap<>(ScreamerType.class);
    private final Set<UUID> disabled = ConcurrentHashMap.newKeySet();
    private final Set<UUID> cooldown = ConcurrentHashMap.newKeySet();
    private BukkitTask autoTask;

    public ScreamerManager(JavaPlugin plugin) {
        this.plugin = plugin;
    }

    public void register(Screamer screamer) {
        screamers.put(screamer.getType(), screamer);
    }

    public Screamer get(ScreamerType type) {
        return screamers.get(type);
    }

    public Collection<ScreamerType> getRegisteredTypes() {
        return Collections.unmodifiableSet(screamers.keySet());
    }

    public boolean isEnabled(ScreamerType type) {
        return plugin.getConfig().getBoolean("enabled-screamers." + type.name(), true);
    }

    public boolean isDisabledForPlayer(UUID uuid) {
        return disabled.contains(uuid);
    }

    public boolean togglePlayer(UUID uuid) {
        if (disabled.remove(uuid)) {
            return true; // now enabled
        } else {
            disabled.add(uuid);
            return false; // now disabled
        }
    }

    public void scare(Player player, ScreamerType type) {
        if (isDisabledForPlayer(player.getUniqueId())) return;
        if (cooldown.contains(player.getUniqueId())) return;

        Screamer screamer = screamers.get(type);
        if (screamer == null) return;

        cooldown.add(player.getUniqueId());
        Bukkit.getScheduler().runTaskLater(plugin, () ->
                cooldown.remove(player.getUniqueId()), 100L); // 5 second cooldown

        try {
            screamer.execute(player);
        } catch (Exception e) {
            plugin.getLogger().warning("Error executing screamer " + type.name() + ": " + e.getMessage());
        }
    }

    public void scareRandom(Player player) {
        List<ScreamerType> available = new ArrayList<>();
        for (ScreamerType type : screamers.keySet()) {
            if (isEnabled(type) && !screamers.get(type).isEventBased()) {
                available.add(type);
            }
        }
        if (available.isEmpty()) return;

        ScreamerType chosen = available.get(ThreadLocalRandom.current().nextInt(available.size()));
        scare(player, chosen);

        // Notify admins
        for (Player p : Bukkit.getOnlinePlayers()) {
            if (p.hasPermission("JumpScares.manage")) {
                p.sendMessage(MsgUtil.get("player-auto-scared", player.getName(), chosen.getDisplayName()));
            }
        }
    }

    public void startAutoScare() {
        stopAutoScare();

        if (!plugin.getConfig().getBoolean("auto-scare.enabled", true)) return;

        int period = plugin.getConfig().getInt("auto-scare.period", 120) * 20;
        double chance = plugin.getConfig().getDouble("auto-scare.chance", 0.3);
        boolean onlyNight = plugin.getConfig().getBoolean("auto-scare.only-at-night", false);
        boolean darkPlaces = plugin.getConfig().getBoolean("auto-scare.dark-places.enabled", true);
        int lightThreshold = plugin.getConfig().getInt("auto-scare.dark-places.light-threshold", 4);
        int minPlayers = plugin.getConfig().getInt("auto-scare.min-players", 1);

        autoTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            Collection<? extends Player> online = Bukkit.getOnlinePlayers();
            if (online.size() < minPlayers) return;
            if (ThreadLocalRandom.current().nextDouble() > chance) return;

            List<Player> candidates = new ArrayList<>();
            for (Player p : online) {
                if (isDisabledForPlayer(p.getUniqueId())) continue;
                if (cooldown.contains(p.getUniqueId())) continue;

                boolean eligible = false;

                if (onlyNight) {
                    long time = p.getWorld().getTime();
                    if (time >= 13000 && time <= 23000) eligible = true;
                } else {
                    eligible = true;
                }

                if (darkPlaces && !eligible) {
                    @SuppressWarnings("deprecation")
                    byte light = p.getLocation().getBlock().getLightLevel();
                    if (light <= lightThreshold) eligible = true;
                }

                if (eligible) candidates.add(p);
            }

            if (candidates.isEmpty()) return;

            Player target = candidates.get(ThreadLocalRandom.current().nextInt(candidates.size()));
            scareRandom(target);
        }, period, period);
    }

    public void stopAutoScare() {
        if (autoTask != null) {
            autoTask.cancel();
            autoTask = null;
        }
    }

    public void cleanup() {
        stopAutoScare();
        disabled.clear();
        cooldown.clear();
    }
}
