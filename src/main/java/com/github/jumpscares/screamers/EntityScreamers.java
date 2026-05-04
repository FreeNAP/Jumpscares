package com.github.jumpscares.screamers;

import com.github.jumpscares.ScreamerType;
import com.github.jumpscares.util.SoundUtil;
import com.github.jumpscares.util.CompatUtil;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;
import org.bukkit.util.Vector;

import java.util.List;

/** Entity-based screamers */
public class EntityScreamers {

    // #2 Angry Wolves
    public static class AngryWolves extends AbstractScreamer {
        public AngryWolves(JavaPlugin plugin) { super(plugin, ScreamerType.ANGRY_WOLVES); }
        @Override
        public void execute(Player player) {
            Location loc = player.getLocation();
            for (int i = 0; i < 4; i++) {
                Location spawnLoc = loc.clone().add(
                        Math.cos(i * Math.PI / 2) * 4, 0, Math.sin(i * Math.PI / 2) * 4);
                Wolf wolf = player.getWorld().spawn(spawnLoc, Wolf.class);
                wolf.setAngry(true);
                wolf.setTarget(player);
                wolf.setMetadata("jumpscares", new FixedMetadataValue(plugin, true));
                SoundUtil.playWolfHowl(player, 1.0f);
                // Remove after 5s and spawn bats
                later(() -> {
                    if (wolf.isValid()) {
                        Location wLoc = wolf.getLocation();
                        wolf.remove();
                        for (int j = 0; j < 3; j++) {
                            Bat bat = wLoc.getWorld().spawn(wLoc, Bat.class);
                            bat.setMetadata("jumpscares", new FixedMetadataValue(plugin, true));
                            removeEntityLater(bat, 60);
                        }
                    }
                }, 100);
            }
            SoundUtil.playGhastScream(player, 1.0f);
        }
    }

    // #3 Bat On Head
    public static class BatOnHead extends AbstractScreamer {
        public BatOnHead(JavaPlugin plugin) { super(plugin, ScreamerType.BAT_ON_HEAD); }
        @Override
        public void execute(Player player) {
            Bat bat = player.getWorld().spawn(player.getEyeLocation(), Bat.class);
            bat.setMetadata("jumpscares", new FixedMetadataValue(plugin, true));
            timer(() -> {
                if (bat.isValid() && player.isOnline()) {
                    bat.teleport(player.getEyeLocation().add(0, 0.3, 0));
                    CompatUtil.addPotion(player, 25, 0, "BLINDNESS");
                    SoundUtil.play(player, 1.5f, 0.3f,
                            "ENTITY_BAT_DEATH", "BAT_DEATH");
                }
            }, 0, 20, 5);
            removeEntityLater(bat, 100);
        }
    }

    // #4 Burning Skull
    public static class BurningSkull extends AbstractScreamer {
        public BurningSkull(JavaPlugin plugin) { super(plugin, ScreamerType.BURNING_SKULL); }
        @Override
        public void execute(Player player) {
            Location spawnLoc = inFront(player, 15);
            spawnLoc.setY(player.getEyeLocation().getY());
            ArmorStand skull = player.getWorld().spawn(spawnLoc, ArmorStand.class);
            skull.setVisible(false);
            skull.setGravity(false);
            skull.setSmall(true);
            skull.setMetadata("jumpscares", new FixedMetadataValue(plugin, true));
            try {
                skull.getEquipment().setHelmet(new org.bukkit.inventory.ItemStack(Material.SKELETON_SKULL));
            } catch (Exception e) {
                skull.getEquipment().setHelmet(new org.bukkit.inventory.ItemStack(Material.valueOf("SKULL_ITEM")));
            }
            skull.setFireTicks(200);

            SoundUtil.playGhastScream(player, 1.5f);

            new BukkitRunnable() {
                int ticks = 0;
                @Override
                public void run() {
                    if (ticks >= 40 || !skull.isValid()) {
                        if (skull.isValid()) skull.remove();
                        SoundUtil.playExplosion(player, 1.0f);
                        cancel();
                        return;
                    }
                    Vector dir = player.getEyeLocation().toVector().subtract(skull.getLocation().toVector()).normalize().multiply(0.5);
                    skull.teleport(skull.getLocation().add(dir));
                    Particle flame = CompatUtil.particle("FLAME");
                    if (flame != null) skull.getWorld().spawnParticle(flame, skull.getLocation(), 5, 0.2, 0.2, 0.2, 0.01);
                    ticks++;
                }
            }.runTaskTimer(plugin, 0, 1);
        }
    }

    // #5 Crazy Guy
    public static class CrazyGuy extends AbstractScreamer {
        public CrazyGuy(JavaPlugin plugin) { super(plugin, ScreamerType.CRAZY_GUY); }
        @Override
        public void execute(Player player) {
            Location spawnLoc = inFront(player, 20);
            ArmorStand guy = player.getWorld().spawn(spawnLoc, ArmorStand.class);
            guy.setVisible(true);
            guy.setGravity(false);
            guy.setMetadata("jumpscares", new FixedMetadataValue(plugin, true));
            SoundUtil.playWitherSpawn(player, 2.0f);

            new BukkitRunnable() {
                int ticks = 0;
                @Override
                public void run() {
                    if (ticks >= 30 || !guy.isValid() || !player.isOnline()) {
                        if (guy.isValid()) guy.remove();
                        cancel();
                        return;
                    }
                    Vector dir = player.getEyeLocation().toVector().subtract(guy.getLocation().toVector()).normalize().multiply(0.8);
                    guy.teleport(guy.getLocation().add(dir));
                    ticks++;
                }
            }.runTaskTimer(plugin, 0, 1);

            later(() -> {
                if (guy.isValid()) guy.remove();
                SoundUtil.playEndermanScream(player, 2.0f);
            }, 35);
        }
    }

    // #7 Creepy Statue
    public static class CreepyStatue extends AbstractScreamer {
        public CreepyStatue(JavaPlugin plugin) { super(plugin, ScreamerType.CREEPY_STATUE); }
        @Override
        public void execute(Player player) {
            Location spawnLoc = inFront(player, 3);
            ArmorStand statue = player.getWorld().spawn(spawnLoc, ArmorStand.class);
            statue.setVisible(true);
            statue.setGravity(false);
            statue.setMetadata("jumpscares", new FixedMetadataValue(plugin, true));
            facePlayer(statue, player);
            SoundUtil.playEndermanScream(player, 1.5f);

            // Rotate head rapidly
            timer(() -> {
                if (statue.isValid()) {
                    Location loc = statue.getLocation();
                    loc.setYaw(loc.getYaw() + 45);
                    statue.teleport(loc);
                    SoundUtil.play(player, 0.5f, 0.3f, "ENTITY_SKELETON_AMBIENT", "SKELETON_IDLE");
                }
            }, 0, 2, 20);

            removeEntityLater(statue, 45);
        }
    }

    // #9 Don't Turn Around
    public static class DontTurnAround extends AbstractScreamer {
        public DontTurnAround(JavaPlugin plugin) { super(plugin, ScreamerType.DONT_TURN_AROUND); }
        @Override
        public void execute(Player player) {
            Location spawnLoc = behind(player, 5);
            ArmorStand statue = player.getWorld().spawn(spawnLoc, ArmorStand.class);
            statue.setVisible(true);
            statue.setGravity(false);
            statue.setMetadata("jumpscares", new FixedMetadataValue(plugin, true));
            facePlayer(statue, player);
            SoundUtil.playScaryAmbient(player, 1.0f);

            new BukkitRunnable() {
                int ticks = 0;
                @Override
                public void run() {
                    if (ticks >= 200 || !statue.isValid() || !player.isOnline()) {
                        if (statue.isValid()) statue.remove();
                        cancel();
                        return;
                    }
                    // Check if player is looking at statue
                    Vector toStatue = statue.getLocation().toVector().subtract(player.getEyeLocation().toVector()).normalize();
                    double dot = player.getEyeLocation().getDirection().dot(toStatue);
                    if (dot > 0.8) { // Player is looking at statue
                        // Rush toward player
                        Vector rush = player.getLocation().toVector().subtract(statue.getLocation().toVector()).normalize().multiply(1.5);
                        statue.teleport(statue.getLocation().add(rush));
                        SoundUtil.playEndermanScream(player, 2.0f);
                        if (statue.getLocation().distanceSquared(player.getLocation()) < 4) {
                            statue.remove();
                            cancel();
                        }
                    }
                    ticks++;
                }
            }.runTaskTimer(plugin, 20, 2);

            removeEntityLater(statue, 210);
        }
    }

    // #11 Fake Creeper
    public static class FakeCreeper extends AbstractScreamer {
        public FakeCreeper(JavaPlugin plugin) { super(plugin, ScreamerType.FAKE_CREEPER); }
        @Override
        public void execute(Player player) {
            Location spawnLoc = behind(player, 3);
            Creeper creeper = player.getWorld().spawn(spawnLoc, Creeper.class);
            creeper.setMetadata("jumpscares", new FixedMetadataValue(plugin, true));
            creeper.setTarget(player);
            SoundUtil.playCreeper(player);

            later(() -> {
                if (creeper.isValid()) {
                    Location cLoc = creeper.getLocation();
                    creeper.remove();
                    SoundUtil.playExplosion(player, 2.0f);
                    Particle ep = CompatUtil.particle("EXPLOSION_EMITTER", "EXPLOSION_HUGE");
                    if (ep != null) cLoc.getWorld().spawnParticle(ep, cLoc, 1);
                }
            }, 40);
        }
    }

    // #15 Falling Spiders
    public static class FallingSpiders extends AbstractScreamer {
        public FallingSpiders(JavaPlugin plugin) { super(plugin, ScreamerType.FALLING_SPIDERS); }
        @Override
        public void execute(Player player) {
            Location loc = player.getLocation();
            for (int i = 0; i < 6; i++) {
                double angle = i * Math.PI / 3;
                Location spawnLoc = loc.clone().add(Math.cos(angle) * 3, 8, Math.sin(angle) * 3);
                Spider spider = player.getWorld().spawn(spawnLoc, Spider.class);
                spider.setMetadata("jumpscares", new FixedMetadataValue(plugin, true));
                later(() -> {
                    if (spider.isValid()) {
                        SoundUtil.play(player, 1.0f, 0.3f,
                                "ENTITY_SPIDER_DEATH", "SPIDER_DEATH");
                        spider.remove();
                    }
                }, 40 + i * 5);
            }
            SoundUtil.playGhastScream(player, 1.0f);
        }
    }

    // #19 Look At Ender
    public static class LookAtEnder extends AbstractScreamer {
        public LookAtEnder(JavaPlugin plugin) { super(plugin, ScreamerType.LOOK_AT_ENDER); }
        @Override
        public void execute(Player player) {
            Location spawnLoc = inFront(player, 5);
            Enderman enderman = player.getWorld().spawn(spawnLoc, Enderman.class);
            enderman.setMetadata("jumpscares", new FixedMetadataValue(plugin, true));
            enderman.setTarget(player);
            SoundUtil.playEndermanScream(player, 1.5f);

            // Gradually aim player camera at enderman
            new BukkitRunnable() {
                int ticks = 0;
                @Override
                public void run() {
                    if (ticks >= 40 || !enderman.isValid() || !player.isOnline()) {
                        if (enderman.isValid()) enderman.remove();
                        cancel();
                        return;
                    }
                    if (ticks % 10 == 0) {
                        SoundUtil.play(player, 1.0f, 0.5f,
                                "ENTITY_ENDERMAN_STARE", "ENDERMAN_STARE", "ENTITY_ENDERMAN_SCREAM");
                    }
                    ticks++;
                }
            }.runTaskTimer(plugin, 0, 1);

            removeEntityLater(enderman, 50);
        }
    }

    // #27 Spinning Mobs
    public static class SpinningMobs extends AbstractScreamer {
        public SpinningMobs(JavaPlugin plugin) { super(plugin, ScreamerType.SPINNING_MOBS); }
        @Override
        public void execute(Player player) {
            List<Entity> nearby = player.getNearbyEntities(10, 10, 10);
            int count = 0;
            for (Entity e : nearby) {
                if (!(e instanceof LivingEntity) || e instanceof Player) continue;
                if (count >= 5) break;
                LivingEntity mob = (LivingEntity) e;
                mob.setMetadata("jumpscares_spinning", new FixedMetadataValue(plugin, true));
                Location orig = mob.getLocation().clone();
                timer(() -> {
                    if (mob.isValid()) {
                        Location loc = mob.getLocation();
                        loc.setYaw(loc.getYaw() + 30);
                        mob.teleport(loc);
                    }
                }, 0, 2, 40);
                count++;
            }
            if (count > 0) {
                SoundUtil.playGhastScream(player, 1.0f);
            } else {
                // No mobs nearby, fallback to sound
                SoundUtil.playEndermanScream(player, 1.5f);
            }
        }
    }

    // #29 They Are Watching You (eyes = invisible armor stands with ender eyes)
    public static class TheyAreWatching extends AbstractScreamer {
        public TheyAreWatching(JavaPlugin plugin) { super(plugin, ScreamerType.THEY_ARE_WATCHING); }
        @Override
        public void execute(Player player) {
            Location loc = player.getLocation();
            for (int i = 0; i < 8; i++) {
                double angle = i * Math.PI / 4;
                double dist = 4 + Math.random() * 3;
                Location eyeLoc = loc.clone().add(Math.cos(angle) * dist, 1.5 + Math.random(), Math.sin(angle) * dist);
                ArmorStand eye = player.getWorld().spawn(eyeLoc, ArmorStand.class);
                eye.setVisible(false);
                eye.setGravity(false);
                eye.setSmall(true);
                eye.setMetadata("jumpscares", new FixedMetadataValue(plugin, true));
                try {
                    eye.getEquipment().setHelmet(new org.bukkit.inventory.ItemStack(Material.ENDER_EYE));
                } catch (Exception ignored) {}
                // Make them look at player continuously
                new BukkitRunnable() {
                    int t = 0;
                    @Override
                    public void run() {
                        if (t >= 100 || !eye.isValid() || !player.isOnline()) {
                            if (eye.isValid()) eye.remove();
                            cancel();
                            return;
                        }
                        facePlayer(eye, player);
                        t++;
                    }
                }.runTaskTimer(plugin, 0, 2);
            }
            SoundUtil.playScaryAmbient(player, 1.5f);
            later(() -> SoundUtil.playEndermanScream(player, 1.0f), 60);
        }
    }

    // #31 Trap Mob
    public static class TrapMob extends AbstractScreamer {
        public TrapMob(JavaPlugin plugin) { super(plugin, ScreamerType.TRAP_MOB); }
        @Override
        public boolean isEventBased() { return true; }
        @Override
        public void execute(Player player) {
            // This will be handled by event listener - set metadata on player
            player.setMetadata("jumpscares_trap_mob", new FixedMetadataValue(plugin, true));
            SoundUtil.playScaryAmbient(player, 0.5f);
        }
    }

    // #32 Watching Mobs
    public static class WatchingMobs extends AbstractScreamer {
        public WatchingMobs(JavaPlugin plugin) { super(plugin, ScreamerType.WATCHING_MOBS); }
        @Override
        public void execute(Player player) {
            List<Entity> nearby = player.getNearbyEntities(15, 15, 15);
            int count = 0;
            for (Entity e : nearby) {
                if (!(e instanceof LivingEntity) || e instanceof Player) continue;
                if (count >= 10) break;
                LivingEntity mob = (LivingEntity) e;
                mob.setAI(false);
                facePlayer(mob, player);

                // Track player for duration
                new BukkitRunnable() {
                    int t = 0;
                    @Override
                    public void run() {
                        if (t >= 100 || !mob.isValid()) {
                            if (mob.isValid()) mob.setAI(true);
                            cancel();
                            return;
                        }
                        facePlayer(mob, player);
                        t++;
                    }
                }.runTaskTimer(plugin, 0, 4);

                later(() -> { if (mob.isValid()) mob.setAI(true); }, 110);
                count++;
            }
            SoundUtil.playScaryAmbient(player, 1.0f);
        }
    }

    // #33 Weeping Angel
    public static class WeepingAngel extends AbstractScreamer {
        public WeepingAngel(JavaPlugin plugin) { super(plugin, ScreamerType.WEEPING_ANGEL); }
        @Override
        public void execute(Player player) {
            Location spawnLoc = behind(player, 8);
            ArmorStand angel = player.getWorld().spawn(spawnLoc, ArmorStand.class);
            angel.setVisible(true);
            angel.setGravity(false);
            angel.setMetadata("jumpscares", new FixedMetadataValue(plugin, true));
            facePlayer(angel, player);

            new BukkitRunnable() {
                int ticks = 0;
                @Override
                public void run() {
                    if (ticks >= 200 || !angel.isValid() || !player.isOnline()) {
                        if (angel.isValid()) angel.remove();
                        cancel();
                        return;
                    }
                    Vector toAngel = angel.getLocation().toVector().subtract(player.getEyeLocation().toVector()).normalize();
                    double dot = player.getEyeLocation().getDirection().dot(toAngel);
                    if (dot < 0.5) {
                        // Player not looking - move toward player
                        Vector move = player.getLocation().toVector().subtract(angel.getLocation().toVector()).normalize().multiply(0.8);
                        angel.teleport(angel.getLocation().add(move));
                        facePlayer(angel, player);
                        if (angel.getLocation().distanceSquared(player.getLocation()) < 4) {
                            SoundUtil.playEndermanScream(player, 2.0f);
                            player.damage(0.01);
                            angel.remove();
                            cancel();
                        }
                    }
                    ticks++;
                }
            }.runTaskTimer(plugin, 20, 3);

            removeEntityLater(angel, 210);
        }
    }

    // #38 Fake Skeleton
    public static class FakeSkeleton extends AbstractScreamer {
        public FakeSkeleton(JavaPlugin plugin) { super(plugin, ScreamerType.FAKE_SKELETON); }
        @Override
        public void execute(Player player) {
            Location spawnLoc = behind(player, 6);
            Skeleton skeleton = player.getWorld().spawn(spawnLoc, Skeleton.class);
            skeleton.setMetadata("jumpscares", new FixedMetadataValue(plugin, true));
            skeleton.setTarget(player);

            SoundUtil.play(player, 1.0f, 0.5f, "ENTITY_SKELETON_AMBIENT", "SKELETON_IDLE");

            new BukkitRunnable() {
                int ticks = 0;
                @Override
                public void run() {
                    if (ticks >= 60 || !skeleton.isValid() || !player.isOnline()) {
                        if (skeleton.isValid()) skeleton.remove();
                        cancel();
                        return;
                    }
                    Vector dir = player.getLocation().toVector().subtract(skeleton.getLocation().toVector()).normalize().multiply(0.3);
                    skeleton.teleport(skeleton.getLocation().add(dir));
                    if (ticks % 20 == 0) {
                        SoundUtil.play(player, 1.0f, 0.5f,
                                "ENTITY_SKELETON_STEP", "SKELETON_WALK");
                    }
                    ticks++;
                }
            }.runTaskTimer(plugin, 0, 1);

            removeEntityLater(skeleton, 70);
        }
    }

    // #40 Scary Player (uses ArmorStand as fake player)
    public static class ScaryPlayer extends AbstractScreamer {
        public ScaryPlayer(JavaPlugin plugin) { super(plugin, ScreamerType.SCARY_PLAYER); }
        @Override
        public void execute(Player player) {
            Location spawnLoc = behind(player, 10);
            ArmorStand fakePlayer = player.getWorld().spawn(spawnLoc, ArmorStand.class);
            fakePlayer.setVisible(true);
            fakePlayer.setGravity(false);
            fakePlayer.setArms(true);
            fakePlayer.setMetadata("jumpscares", new FixedMetadataValue(plugin, true));
            facePlayer(fakePlayer, player);

            new BukkitRunnable() {
                int ticks = 0;
                boolean noticed = false;
                @Override
                public void run() {
                    if (ticks >= 300 || !fakePlayer.isValid() || !player.isOnline()) {
                        if (fakePlayer.isValid()) fakePlayer.remove();
                        cancel();
                        return;
                    }
                    facePlayer(fakePlayer, player);

                    if (!noticed) {
                        Vector toFake = fakePlayer.getLocation().toVector().subtract(player.getEyeLocation().toVector()).normalize();
                        double dot = player.getEyeLocation().getDirection().dot(toFake);
                        if (dot > 0.7) {
                            noticed = true;
                            SoundUtil.playEndermanScream(player, 2.0f);
                        }
                    } else {
                        Vector rush = player.getLocation().toVector().subtract(fakePlayer.getLocation().toVector()).normalize().multiply(0.6);
                        fakePlayer.teleport(fakePlayer.getLocation().add(rush));
                        if (fakePlayer.getLocation().distanceSquared(player.getLocation()) < 4) {
                            SoundUtil.playGhastScream(player, 2.0f);
                            fakePlayer.remove();
                            cancel();
                        }
                    }
                    ticks++;
                }
            }.runTaskTimer(plugin, 20, 2);

            removeEntityLater(fakePlayer, 310);
        }
    }
}
