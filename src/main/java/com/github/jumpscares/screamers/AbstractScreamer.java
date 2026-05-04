package com.github.jumpscares.screamers;

import com.github.jumpscares.Screamer;
import com.github.jumpscares.ScreamerType;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public abstract class AbstractScreamer implements Screamer {

    protected final JavaPlugin plugin;
    protected final ScreamerType type;

    protected AbstractScreamer(JavaPlugin plugin, ScreamerType type) {
        this.plugin = plugin;
        this.type = type;
    }

    @Override
    public ScreamerType getType() {
        return type;
    }

    protected void later(Runnable task, long ticks) {
        Bukkit.getScheduler().runTaskLater(plugin, task, ticks);
    }

    protected void timer(Runnable task, long delay, long period, int repeats) {
        new BukkitRunnable() {
            int count = 0;
            @Override
            public void run() {
                if (count >= repeats) { cancel(); return; }
                task.run();
                count++;
            }
        }.runTaskTimer(plugin, delay, period);
    }

    protected Location behind(Player player, double distance) {
        Location loc = player.getLocation().clone();
        Vector dir = loc.getDirection().normalize().multiply(-distance);
        loc.add(dir);
        loc.setY(player.getLocation().getY());
        return loc;
    }

    protected Location inFront(Player player, double distance) {
        Location loc = player.getLocation().clone();
        Vector dir = loc.getDirection().normalize().multiply(distance);
        loc.add(dir);
        loc.setY(player.getLocation().getY());
        return loc;
    }

    protected void removeEntityLater(Entity entity, long ticks) {
        later(() -> {
            if (entity.isValid()) entity.remove();
        }, ticks);
    }

    protected void facePlayer(LivingEntity entity, Player player) {
        Location eLoc = entity.getLocation();
        Location pLoc = player.getLocation();
        Vector dir = pLoc.toVector().subtract(eLoc.toVector()).normalize();
        eLoc.setDirection(dir);
        entity.teleport(eLoc);
    }
}
