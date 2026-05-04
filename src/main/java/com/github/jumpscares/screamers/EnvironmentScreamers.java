package com.github.jumpscares.screamers;

import com.github.jumpscares.ScreamerType;
import com.github.jumpscares.util.SoundUtil;
import org.bukkit.*;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Openable;
import com.github.jumpscares.util.CompatUtil;
import org.bukkit.entity.*;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

/** Environment-based screamers */
public class EnvironmentScreamers {

    // #1 Angry Chest
    public static class AngryChest extends AbstractScreamer {
        public AngryChest(JavaPlugin plugin) { super(plugin, ScreamerType.ANGRY_CHEST); }
        @Override
        public boolean isEventBased() { return true; }
        @Override
        public void execute(Player player) {
            // Mark player - handled by InventoryOpenEvent listener
            player.setMetadata("jumpscares_angry_chest", new FixedMetadataValue(plugin, true));
            SoundUtil.playScaryAmbient(player, 0.3f);
        }
    }

    // #8 Darkness
    public static class Darkness extends AbstractScreamer {
        public Darkness(JavaPlugin plugin) { super(plugin, ScreamerType.DARKNESS); }
        @Override
        public void execute(Player player) {
            player.addPotionEffect(new org.bukkit.potion.PotionEffect(
                    org.bukkit.potion.PotionEffectType.BLINDNESS, 100, 0, false, false));
            SoundUtil.playScaryAmbient(player, 1.5f);
            later(() -> SoundUtil.playGhastScream(player, 1.0f), 40);
            later(() -> SoundUtil.playEndermanScream(player, 0.8f), 80);
        }
    }

    // #13 Fake Lava
    public static class FakeLava extends AbstractScreamer {
        public FakeLava(JavaPlugin plugin) { super(plugin, ScreamerType.FAKE_LAVA); }
        @Override
        public void execute(Player player) {
            Location loc = player.getLocation();
            List<Block> changed = new ArrayList<>();
            Map<Location, BlockData> originals = new HashMap<>();

            // Create fake lava pool (3x3) one block below
            for (int x = -1; x <= 1; x++) {
                for (int z = -1; z <= 1; z++) {
                    Block b = loc.getWorld().getBlockAt(loc.getBlockX() + x, loc.getBlockY() - 1, loc.getBlockZ() + z);
                    originals.put(b.getLocation(), b.getBlockData().clone());
                    player.sendBlockChange(b.getLocation(), Material.LAVA.createBlockData());
                    changed.add(b);
                }
            }

            SoundUtil.play(player, 1.0f, 0.5f, "BLOCK_LAVA_POP", "LAVA_POP");
            SoundUtil.playGhastScream(player, 1.5f);

            // Simulate fake damage
            timer(() -> {
                if (player.isOnline()) {
                    SoundUtil.play(player, 0.5f, 1.0f, "ENTITY_PLAYER_HURT", "HURT_FLESH");
                }
            }, 20, 20, 4);

            // Restore after 5 seconds
            later(() -> {
                for (Block b : changed) {
                    BlockData orig = originals.get(b.getLocation());
                    if (orig != null) {
                        player.sendBlockChange(b.getLocation(), orig);
                    }
                }
            }, 100);
        }
    }

    // #14 Fake TNT
    public static class FakeTNT extends AbstractScreamer {
        public FakeTNT(JavaPlugin plugin) { super(plugin, ScreamerType.FAKE_TNT); }
        @Override
        public void execute(Player player) {
            Location loc = player.getLocation();
            TNTPrimed tnt = player.getWorld().spawn(loc, TNTPrimed.class);
            tnt.setFuseTicks(30);
            tnt.setMetadata("jumpscares", new FixedMetadataValue(plugin, true));
            // Prevent actual damage - the entity is just visual
            tnt.setYield(0);

            SoundUtil.playCreeper(player);

            later(() -> {
                if (tnt.isValid()) tnt.remove();
                SoundUtil.playExplosion(player, 2.0f);
                Particle ep = CompatUtil.particle("EXPLOSION_EMITTER", "EXPLOSION_HUGE");
                if (ep != null) player.getWorld().spawnParticle(ep, loc, 1);
            }, 30);
        }
    }

    // #16 Fireworks
    public static class ScaryFireworks extends AbstractScreamer {
        public ScaryFireworks(JavaPlugin plugin) { super(plugin, ScreamerType.FIREWORKS); }
        @Override
        public void execute(Player player) {
            Location loc = player.getLocation();
            for (int i = 0; i < 3; i++) {
                later(() -> {
                    Firework fw = player.getWorld().spawn(loc, Firework.class);
                    org.bukkit.inventory.meta.FireworkMeta meta = fw.getFireworkMeta();
                    meta.addEffect(org.bukkit.FireworkEffect.builder()
                            .with(org.bukkit.FireworkEffect.Type.CREEPER)
                            .withColor(Color.RED, Color.BLACK)
                            .withFade(Color.PURPLE)
                            .build());
                    meta.setPower(0);
                    fw.setFireworkMeta(meta);
                    fw.setMetadata("jumpscares", new FixedMetadataValue(plugin, true));
                }, i * 10L);
            }
            SoundUtil.playGhastScream(player, 1.0f);
        }
    }

    // #18 Lightning
    public static class LightningScare extends AbstractScreamer {
        public LightningScare(JavaPlugin plugin) { super(plugin, ScreamerType.LIGHTNING); }
        @Override
        public void execute(Player player) {
            Location loc = player.getLocation();
            for (int i = 0; i < 5; i++) {
                later(() -> {
                    double angle = Math.random() * Math.PI * 2;
                    double dist = 2 + Math.random() * 5;
                    Location strike = loc.clone().add(Math.cos(angle) * dist, 0, Math.sin(angle) * dist);
                    // Use effect-only lightning to prevent damage
                    player.getWorld().strikeLightningEffect(strike);
                }, i * 10L);
            }
        }
    }

    // #23 Something Inside (event-based: door)
    public static class SomethingInside extends AbstractScreamer {
        public SomethingInside(JavaPlugin plugin) { super(plugin, ScreamerType.SOMETHING_INSIDE); }
        @Override
        public boolean isEventBased() { return true; }
        @Override
        public void execute(Player player) {
            player.setMetadata("jumpscares_something_inside", new FixedMetadataValue(plugin, true));
            SoundUtil.playScaryAmbient(player, 0.3f);
        }
    }

    // #34 Welcome Home (event-based: door)
    public static class WelcomeHome extends AbstractScreamer {
        public WelcomeHome(JavaPlugin plugin) { super(plugin, ScreamerType.WELCOME_HOME); }
        @Override
        public boolean isEventBased() { return true; }
        @Override
        public void execute(Player player) {
            player.setMetadata("jumpscares_welcome_home", new FixedMetadataValue(plugin, true));
            SoundUtil.playScaryAmbient(player, 0.3f);
        }
    }

    // #35 Windows Crasher
    public static class WindowsCrasher extends AbstractScreamer {
        public WindowsCrasher(JavaPlugin plugin) { super(plugin, ScreamerType.WINDOWS_CRASHER); }
        @Override
        public void execute(Player player) {
            Location loc = player.getLocation();
            List<Block> glassBlocks = new ArrayList<>();
            Map<Location, BlockData> originals = new HashMap<>();

            // Find glass blocks in radius 8
            for (int x = -8; x <= 8; x++) {
                for (int y = -3; y <= 3; y++) {
                    for (int z = -8; z <= 8; z++) {
                        Block b = loc.getWorld().getBlockAt(loc.getBlockX() + x, loc.getBlockY() + y, loc.getBlockZ() + z);
                        if (isGlass(b.getType())) {
                            glassBlocks.add(b);
                            originals.put(b.getLocation(), b.getBlockData().clone());
                        }
                    }
                }
            }

            if (glassBlocks.isEmpty()) {
                // No glass nearby, just play sound
                SoundUtil.playGlassBreak(loc);
                SoundUtil.playGhastScream(player, 1.0f);
                return;
            }

            // Break glass
            for (Block b : glassBlocks) {
                player.sendBlockChange(b.getLocation(), Material.AIR.createBlockData());
                SoundUtil.playGlassBreak(b.getLocation());
            }

            SoundUtil.playGhastScream(player, 1.0f);

            // Restore after 5 seconds
            later(() -> {
                for (Block b : glassBlocks) {
                    BlockData orig = originals.get(b.getLocation());
                    if (orig != null) {
                        player.sendBlockChange(b.getLocation(), orig);
                    }
                }
            }, 100);
        }

        private boolean isGlass(Material mat) {
            String name = mat.name();
            return name.contains("GLASS") && !name.contains("BOTTLE");
        }
    }

    // #36 Poltergeist Doors
    public static class PoltergeistDoors extends AbstractScreamer {
        public PoltergeistDoors(JavaPlugin plugin) { super(plugin, ScreamerType.POLTERGEIST_DOORS); }
        @Override
        public void execute(Player player) {
            Location loc = player.getLocation();
            List<Block> doors = new ArrayList<>();

            for (int x = -8; x <= 8; x++) {
                for (int y = -2; y <= 2; y++) {
                    for (int z = -8; z <= 8; z++) {
                        Block b = loc.getWorld().getBlockAt(loc.getBlockX() + x, loc.getBlockY() + y, loc.getBlockZ() + z);
                        if (b.getBlockData() instanceof Openable) {
                            doors.add(b);
                        }
                    }
                }
            }

            if (doors.isEmpty()) {
                SoundUtil.playScaryAmbient(player, 1.0f);
                return;
            }

            timer(() -> {
                for (Block b : doors) {
                    if (b.getBlockData() instanceof Openable) {
                        Openable openable = (Openable) b.getBlockData();
                        openable.setOpen(!openable.isOpen());
                        b.setBlockData(openable);
                        if (openable.isOpen()) SoundUtil.playDoorOpen(b.getLocation());
                        else SoundUtil.playDoorClose(b.getLocation());
                    }
                }
            }, 0, 10, 8);
        }
    }

    // #37 Poltergeist Light
    public static class PoltergeistLight extends AbstractScreamer {
        public PoltergeistLight(JavaPlugin plugin) { super(plugin, ScreamerType.POLTERGEIST_LIGHT); }
        @Override
        public void execute(Player player) {
            Location loc = player.getLocation();
            List<Block> torches = new ArrayList<>();
            Map<Location, BlockData> originals = new HashMap<>();

            for (int x = -8; x <= 8; x++) {
                for (int y = -3; y <= 3; y++) {
                    for (int z = -8; z <= 8; z++) {
                        Block b = loc.getWorld().getBlockAt(loc.getBlockX() + x, loc.getBlockY() + y, loc.getBlockZ() + z);
                        if (isTorch(b.getType())) {
                            torches.add(b);
                            originals.put(b.getLocation(), b.getBlockData().clone());
                        }
                    }
                }
            }

            if (torches.isEmpty()) {
                SoundUtil.playScaryAmbient(player, 1.0f);
                return;
            }

            // Flicker torches (toggle on/off)
            timer(() -> {
                for (Block b : torches) {
                    if (b.getType() == Material.AIR) {
                        BlockData orig = originals.get(b.getLocation());
                        if (orig != null) player.sendBlockChange(b.getLocation(), orig);
                    } else {
                        player.sendBlockChange(b.getLocation(), Material.AIR.createBlockData());
                    }
                }
            }, 0, 5, 12);

            // Restore
            later(() -> {
                for (Block b : torches) {
                    BlockData orig = originals.get(b.getLocation());
                    if (orig != null) player.sendBlockChange(b.getLocation(), orig);
                }
            }, 70);

            SoundUtil.playScaryAmbient(player, 1.0f);
        }

        private boolean isTorch(Material mat) {
            String name = mat.name();
            return name.contains("TORCH") && !name.contains("REDSTONE");
        }
    }
}
