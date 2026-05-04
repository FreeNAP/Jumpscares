package com.github.jumpscares.listener;

import com.github.jumpscares.Jumpscares;
import com.github.jumpscares.util.SoundUtil;
import org.bukkit.Location;
import org.bukkit.block.data.Openable;
import org.bukkit.entity.*;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

public class ScreamerListener implements Listener {

    private final Jumpscares plugin;

    public ScreamerListener(Jumpscares plugin) {
        this.plugin = plugin;
    }

    // Angry Chest - close chest on open
    @EventHandler(priority = EventPriority.HIGH)
    public void onChestOpen(InventoryOpenEvent event) {
        if (!(event.getPlayer() instanceof Player)) return;
        Player player = (Player) event.getPlayer();
        if (!player.hasMetadata("jumpscares_angry_chest")) return;

        if (event.getInventory().getType() == InventoryType.CHEST ||
            event.getInventory().getType() == InventoryType.ENDER_CHEST) {
            player.removeMetadata("jumpscares_angry_chest", plugin);
            event.setCancelled(true);
            SoundUtil.play(player, 2.0f, 0.3f, "BLOCK_CHEST_CLOSE", "CHEST_CLOSE");
            SoundUtil.playGhastScream(player, 1.5f);

            plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
                SoundUtil.playEndermanScream(player, 1.0f);
            }, 10);
        }
    }

    // Pushing Mob - next hit mob pushes player
    @EventHandler(priority = EventPriority.HIGH)
    public void onPushingMobHit(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player)) return;
        Player player = (Player) event.getDamager();
        if (!player.hasMetadata("jumpscares_pushing_mob")) return;
        if (!(event.getEntity() instanceof LivingEntity)) return;

        player.removeMetadata("jumpscares_pushing_mob", plugin);
        LivingEntity mob = (LivingEntity) event.getEntity();

        // Face and scream
        Location mLoc = mob.getLocation();
        Vector dir = player.getLocation().toVector().subtract(mLoc.toVector()).normalize();
        mLoc.setDirection(dir);
        mob.teleport(mLoc);

        SoundUtil.playEndermanScream(player, 2.0f);

        // Push player far away
        Vector push = player.getLocation().toVector().subtract(mob.getLocation().toVector()).normalize().multiply(3).setY(0.8);
        player.setVelocity(push);
        event.setCancelled(true);
    }

    // Trap Mob - animal turns into enderman
    @EventHandler(priority = EventPriority.HIGH)
    public void onTrapMobHit(EntityDamageByEntityEvent event) {
        if (!(event.getDamager() instanceof Player)) return;
        Player player = (Player) event.getDamager();
        if (!player.hasMetadata("jumpscares_trap_mob")) return;
        if (!(event.getEntity() instanceof Animals)) return;

        player.removeMetadata("jumpscares_trap_mob", plugin);
        Entity animal = event.getEntity();
        Location loc = animal.getLocation();
        animal.remove();

        Enderman enderman = loc.getWorld().spawn(loc, Enderman.class);
        enderman.setTarget(player);
        enderman.setMetadata("jumpscares", new FixedMetadataValue(plugin, true));
        SoundUtil.playEndermanScream(player, 2.0f);

        // Remove after 8 seconds
        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (enderman.isValid()) enderman.remove();
        }, 160);

        event.setCancelled(true);
    }

    // Something Inside - door closes and knocking
    @EventHandler(priority = EventPriority.HIGH)
    public void onSomethingInsideDoor(PlayerInteractEvent event) {
        if (event.getClickedBlock() == null) return;
        Player player = event.getPlayer();
        if (!player.hasMetadata("jumpscares_something_inside")) return;
        if (!(event.getClickedBlock().getBlockData() instanceof Openable)) return;

        player.removeMetadata("jumpscares_something_inside", plugin);
        event.setCancelled(true);

        // Close the door
        Openable openable = (Openable) event.getClickedBlock().getBlockData();
        openable.setOpen(false);
        event.getClickedBlock().setBlockData(openable);
        SoundUtil.playDoorClose(event.getClickedBlock().getLocation());

        // Knocking sounds
        Location doorLoc = event.getClickedBlock().getLocation();
        new BukkitRunnable() {
            int count = 0;
            @Override
            public void run() {
                if (count >= 6) {
                    SoundUtil.playGhastScream(player, 1.5f);
                    cancel();
                    return;
                }
                SoundUtil.play(player, 1.5f, 0.5f,
                        "BLOCK_WOODEN_DOOR_CLOSE", "DOOR_CLOSE");
                SoundUtil.play(player, 0.8f, 0.3f,
                        "ENTITY_ZOMBIE_ATTACK_WOODEN_DOOR", "ZOMBIE_WOOD");
                count++;
            }
        }.runTaskTimer(plugin, 10, 8);
    }

    // Welcome Home - door opens and statue flies in
    @EventHandler(priority = EventPriority.HIGH)
    public void onWelcomeHomeDoor(PlayerInteractEvent event) {
        if (event.getClickedBlock() == null) return;
        Player player = event.getPlayer();
        if (!player.hasMetadata("jumpscares_welcome_home")) return;
        if (!(event.getClickedBlock().getBlockData() instanceof Openable)) return;

        player.removeMetadata("jumpscares_welcome_home", plugin);

        Location doorLoc = event.getClickedBlock().getLocation().add(0.5, 0, 0.5);
        ArmorStand statue = player.getWorld().spawn(doorLoc.clone().add(
                player.getLocation().getDirection().multiply(3)), ArmorStand.class);
        statue.setVisible(true);
        statue.setGravity(false);
        statue.setMetadata("jumpscares", new FixedMetadataValue(plugin, true));

        SoundUtil.playEndermanScream(player, 2.0f);

        new BukkitRunnable() {
            int t = 0;
            @Override
            public void run() {
                if (t >= 20 || !statue.isValid()) {
                    if (statue.isValid()) statue.remove();
                    cancel();
                    return;
                }
                Vector dir = player.getLocation().toVector().subtract(statue.getLocation().toVector()).normalize().multiply(0.6);
                statue.teleport(statue.getLocation().add(dir));
                t++;
            }
        }.runTaskTimer(plugin, 0, 1);

        plugin.getServer().getScheduler().runTaskLater(plugin, () -> {
            if (statue.isValid()) statue.remove();
        }, 25);
    }

    // Prevent jumpscares entities from dropping loot or dealing real damage
    @EventHandler(priority = EventPriority.HIGH)
    public void onJumpscareEntityDamage(EntityDamageByEntityEvent event) {
        if (event.getDamager().hasMetadata("jumpscares")) {
            if (event.getEntity() instanceof Player) {
                event.setCancelled(true);
            }
        }
    }

    // To The Heaven - prevent fall damage
    @EventHandler(priority = EventPriority.HIGH)
    public void onFallDamage(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        if (event.getCause() != EntityDamageEvent.DamageCause.FALL) return;
        Player player = (Player) event.getEntity();
        if (player.hasMetadata("jumpscares_heaven")) {
            event.setCancelled(true);
            player.removeMetadata("jumpscares_heaven", plugin);
        }
    }

    // Fake Damage - prevent actual death
    @EventHandler(priority = EventPriority.HIGH)
    public void onFakeDamageDeath(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Player)) return;
        Player player = (Player) event.getEntity();
        if (player.hasMetadata("jumpscares_fake_damage")) {
            if (player.getHealth() - event.getFinalDamage() <= 0) {
                event.setCancelled(true);
            }
        }
    }
}
