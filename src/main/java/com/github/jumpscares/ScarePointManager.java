package com.github.jumpscares;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitTask;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class ScarePointManager {

    private final JavaPlugin plugin;
    private final ScreamerManager screamerManager;
    private final List<ScarePoint> points = new ArrayList<>();
    private final Set<String> enteredPlayers = ConcurrentHashMap.newKeySet(); // "uuid:pointId"
    private File file;
    private FileConfiguration data;
    private BukkitTask checkTask;
    private int nextId = 1;

    public ScarePointManager(JavaPlugin plugin, ScreamerManager screamerManager) {
        this.plugin = plugin;
        this.screamerManager = screamerManager;
    }

    public void load() {
        file = new File(plugin.getDataFolder(), "scarepoints.yml");
        if (!file.exists()) {
            try { file.createNewFile(); } catch (IOException ignored) {}
        }
        data = YamlConfiguration.loadConfiguration(file);
        points.clear();

        ConfigurationSection section = data.getConfigurationSection("points");
        if (section == null) return;

        for (String key : section.getKeys(false)) {
            ConfigurationSection ps = section.getConfigurationSection(key);
            if (ps == null) continue;

            int id = Integer.parseInt(key);
            String world = ps.getString("world", "world");
            double x = ps.getDouble("x");
            double y = ps.getDouble("y");
            double z = ps.getDouble("z");
            String screamer = ps.getString("screamer", "SOUND_SCREAM");
            double radius = ps.getDouble("radius", 5.0);
            String modeStr = ps.getString("mode", "ENTER");

            if (Bukkit.getWorld(world) == null) continue;

            ScreamerType type = ScreamerType.fromName(screamer);
            if (type == null) type = ScreamerType.SOUND_SCREAM;

            ScarePoint.Mode mode;
            try { mode = ScarePoint.Mode.valueOf(modeStr.toUpperCase()); }
            catch (Exception e) { mode = ScarePoint.Mode.ENTER; }

            Location loc = new Location(Bukkit.getWorld(world), x, y, z);
            points.add(new ScarePoint(id, loc, type, radius, mode));

            if (id >= nextId) nextId = id + 1;
        }
    }

    public void save() {
        data = new YamlConfiguration();
        for (ScarePoint p : points) {
            String path = "points." + p.getId();
            data.set(path + ".world", p.getLocation().getWorld().getName());
            data.set(path + ".x", p.getLocation().getX());
            data.set(path + ".y", p.getLocation().getY());
            data.set(path + ".z", p.getLocation().getZ());
            data.set(path + ".screamer", p.getScreamerType().name());
            data.set(path + ".radius", p.getRadius());
            data.set(path + ".mode", p.getMode().name());
        }
        try { data.save(file); } catch (IOException e) {
            plugin.getLogger().warning("Failed to save scarepoints: " + e.getMessage());
        }
    }

    public ScarePoint create(Location loc, ScreamerType type, double radius, ScarePoint.Mode mode) {
        ScarePoint point = new ScarePoint(nextId++, loc, type, radius, mode);
        points.add(point);
        save();
        return point;
    }

    public boolean remove(int id) {
        boolean removed = points.removeIf(p -> p.getId() == id);
        if (removed) save();
        return removed;
    }

    public List<ScarePoint> getPoints() {
        return Collections.unmodifiableList(points);
    }

    public void startChecking() {
        stopChecking();
        checkTask = Bukkit.getScheduler().runTaskTimer(plugin, () -> {
            for (Player player : Bukkit.getOnlinePlayers()) {
                if (screamerManager.isDisabledForPlayer(player.getUniqueId())) continue;

                for (ScarePoint point : points) {
                    String key = player.getUniqueId() + ":" + point.getId();
                    boolean inRange = point.isInRange(player.getLocation());

                    if (point.getMode() == ScarePoint.Mode.ENTER) {
                        if (inRange && !enteredPlayers.contains(key)) {
                            enteredPlayers.add(key);
                            screamerManager.scare(player, point.getScreamerType());
                        } else if (!inRange) {
                            enteredPlayers.remove(key);
                        }
                    } else { // STAY
                        if (inRange) {
                            screamerManager.scare(player, point.getScreamerType());
                        }
                    }
                }
            }
        }, 20L, 20L);
    }

    public void stopChecking() {
        if (checkTask != null) {
            checkTask.cancel();
            checkTask = null;
        }
    }

    public void cleanup() {
        stopChecking();
        enteredPlayers.clear();
    }
}
