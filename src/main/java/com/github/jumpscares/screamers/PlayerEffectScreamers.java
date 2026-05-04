package com.github.jumpscares.screamers;

import com.github.jumpscares.ScreamerType;
import com.github.jumpscares.util.SoundUtil;
import org.bukkit.*;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.metadata.FixedMetadataValue;
import org.bukkit.plugin.java.JavaPlugin;
import com.github.jumpscares.util.CompatUtil;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.scheduler.BukkitRunnable;

/** Player-effect screamers */
public class PlayerEffectScreamers {

    // #12 Fake Damage
    public static class FakeDamage extends AbstractScreamer {
        public FakeDamage(JavaPlugin plugin) { super(plugin, ScreamerType.FAKE_DAMAGE); }
        @Override
        public void execute(Player player) {
            double originalHealth = player.getHealth();
            player.setMetadata("jumpscares_fake_damage", new FixedMetadataValue(plugin, true));
            player.setMetadata("jumpscares_original_health", new FixedMetadataValue(plugin, originalHealth));

            new BukkitRunnable() {
                int ticks = 0;
                @Override
                public void run() {
                    if (ticks >= 5 || !player.isOnline()) {
                        if (player.isOnline()) {
                            player.setHealth(originalHealth);
                            player.removeMetadata("jumpscares_fake_damage", plugin);
                            player.removeMetadata("jumpscares_original_health", plugin);
                        }
                        cancel();
                        return;
                    }
                    double newHealth = Math.max(0.5, player.getHealth() - 3.0);
                    player.setHealth(newHealth);
                    SoundUtil.play(player, 1.0f, 1.0f, "ENTITY_PLAYER_HURT", "HURT_FLESH");
                    ticks++;
                }
            }.runTaskTimer(plugin, 10, 15);

            // Safety restore
            later(() -> {
                if (player.isOnline() && player.hasMetadata("jumpscares_fake_damage")) {
                    player.setHealth(originalHealth);
                    player.removeMetadata("jumpscares_fake_damage", plugin);
                    player.removeMetadata("jumpscares_original_health", plugin);
                }
            }, 100);
        }
    }

    // #20 Look Down
    public static class LookDown extends AbstractScreamer {
        public LookDown(JavaPlugin plugin) { super(plugin, ScreamerType.LOOK_DOWN); }
        @Override
        public void execute(Player player) {
            Location loc = player.getLocation().clone();
            loc.setPitch(90); // Look straight down
            player.teleport(loc);
            SoundUtil.playEndermanScream(player, 2.0f);
        }
    }

    // #21 Pumpkin Helmet
    public static class PumpkinHelmet extends AbstractScreamer {
        public PumpkinHelmet(JavaPlugin plugin) { super(plugin, ScreamerType.PUMPKIN_HELMET); }
        @Override
        public void execute(Player player) {
            ItemStack originalHelmet = player.getInventory().getHelmet();
            ItemStack pumpkin;
            try {
                pumpkin = new ItemStack(Material.CARVED_PUMPKIN);
            } catch (Exception e) {
                pumpkin = new ItemStack(Material.valueOf("PUMPKIN"));
            }

            ItemStack finalPumpkin = pumpkin;
            timer(() -> {
                if (player.isOnline()) {
                    player.getInventory().setHelmet(finalPumpkin);
                    SoundUtil.play(player, 1.0f, 0.3f,
                            "ENTITY_GHAST_SCREAM", "GHAST_SCREAM");
                    later(() -> {
                        if (player.isOnline()) player.getInventory().setHelmet(null);
                    }, 3);
                }
            }, 0, 4, 5);

            // Restore original helmet
            later(() -> {
                if (player.isOnline()) player.getInventory().setHelmet(originalHelmet);
            }, 30);
        }
    }

    // #22 Pushing Mob (event-based)
    public static class PushingMob extends AbstractScreamer {
        public PushingMob(JavaPlugin plugin) { super(plugin, ScreamerType.PUSHING_MOB); }
        @Override
        public boolean isEventBased() { return true; }
        @Override
        public void execute(Player player) {
            player.setMetadata("jumpscares_pushing_mob", new FixedMetadataValue(plugin, true));
            SoundUtil.playScaryAmbient(player, 0.3f);
        }
    }

    // #28 Spinning Player
    public static class SpinningPlayer extends AbstractScreamer {
        public SpinningPlayer(JavaPlugin plugin) { super(plugin, ScreamerType.SPINNING_PLAYER); }
        @Override
        public void execute(Player player) {
            SoundUtil.playGhastScream(player, 1.5f);
            timer(() -> {
                if (player.isOnline()) {
                    Location loc = player.getLocation();
                    loc.setYaw(loc.getYaw() + 60 + (float)(Math.random() * 60));
                    loc.setPitch((float)(Math.random() * 60 - 30));
                    player.teleport(loc);
                    SoundUtil.play(player, 0.5f, 0.3f,
                            "ENTITY_ENDERMAN_TELEPORT", "ENDERMAN_TELEPORT");
                }
            }, 0, 4, 10);
        }
    }

    // #30 To The Heaven
    public static class ToTheHeaven extends AbstractScreamer {
        public ToTheHeaven(JavaPlugin plugin) { super(plugin, ScreamerType.TO_THE_HEAVEN); }
        @Override
        public void execute(Player player) {
            player.setMetadata("jumpscares_heaven", new FixedMetadataValue(plugin, true));
            player.setVelocity(new org.bukkit.util.Vector(0, 4.0, 0));
            SoundUtil.playGhastScream(player, 2.0f);
            CompatUtil.addPotion(player, 200, 5, "SLOW_FALLING", "LEVITATION");

            // Remove fall damage protection later
            later(() -> {
                if (player.isOnline()) {
                    player.removeMetadata("jumpscares_heaven", plugin);
                }
            }, 200);
        }
    }

    // #39 Fake Warden
    public static class FakeWarden extends AbstractScreamer {
        public FakeWarden(JavaPlugin plugin) { super(plugin, ScreamerType.FAKE_WARDEN); }
        @Override
        public void execute(Player player) {
            // Play warden-like sounds and effects
            CompatUtil.addPotion(player, 100, 0, "DARKNESS", "BLINDNESS");
            SoundUtil.playWardenEmerge(player, 2.0f);

            later(() -> SoundUtil.playWardenHeartbeat(player, 1.0f), 30);
            later(() -> SoundUtil.playWardenHeartbeat(player, 1.5f), 50);
            later(() -> {
                SoundUtil.play(player, 2.0f, 0.5f,
                        "ENTITY_WARDEN_ROAR", "ENTITY_RAVAGER_ROAR",
                        "ENTITY_ENDER_DRAGON_GROWL", "ENDERDRAGON_GROWL");
                CompatUtil.spawnParticle(player, 30, 2, 1, 2, "SCULK_SOUL", "SOUL", "SMOKE_LARGE");
            }, 70);
            later(() -> {
                CompatUtil.removePotion(player, "DARKNESS", "BLINDNESS");
            }, 100);
        }
    }

    // #41 Image Screamer (simulated with title + sound since we can't send custom textures)
    public static class ImageScreamer extends AbstractScreamer {
        public ImageScreamer(JavaPlugin plugin) { super(plugin, ScreamerType.IMAGE_SCREAMER); }
        @Override
        public void execute(Player player) {
            // Send a scary title as substitute for image
            player.sendTitle(
                    ChatColor.RED + "" + ChatColor.BOLD + "☠",
                    ChatColor.DARK_RED + "...",
                    0, 20, 5
            );
            SoundUtil.playGhastScream(player, 2.0f);
            SoundUtil.playEndermanScream(player, 2.0f);
            later(() -> SoundUtil.playWitherSpawn(player, 1.5f), 10);
        }
    }
}
