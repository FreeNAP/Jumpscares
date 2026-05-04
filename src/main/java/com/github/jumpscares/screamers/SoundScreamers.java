package com.github.jumpscares.screamers;

import com.github.jumpscares.ScreamerType;
import com.github.jumpscares.util.SoundUtil;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import com.github.jumpscares.util.CompatUtil;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.concurrent.ThreadLocalRandom;

/** Sound-only screamers: CreepyLaugh, FuneralMarch, SoundScream, SoundSteps, SoundColossus, ElderCurse */
public class SoundScreamers {

    // #6 Creepy Laugh
    public static class CreepyLaugh extends AbstractScreamer {
        public CreepyLaugh(JavaPlugin plugin) { super(plugin, ScreamerType.CREEPY_LAUGH); }
        @Override
        public void execute(Player player) {
            SoundUtil.play(player, 1.0f, 0.5f,
                    "ENTITY_WITCH_CELEBRATE", "ENTITY_WITCH_AMBIENT", "ENTITY_EVOKER_CELEBRATE");
            later(() -> SoundUtil.play(player, 1.0f, 0.3f,
                    "ENTITY_WITCH_CELEBRATE", "ENTITY_WITCH_AMBIENT"), 15);
            later(() -> SoundUtil.playGhastScream(player, 0.8f), 30);
        }
    }

    // #17 Funeral March
    public static class FuneralMarch extends AbstractScreamer {
        public FuneralMarch(JavaPlugin plugin) { super(plugin, ScreamerType.FUNERAL_MARCH); }
        @Override
        public void execute(Player player) {
            // Simulate funeral march with note block sounds
            timer(() -> SoundUtil.play(player, 0.7f, 0.5f,
                    "BLOCK_NOTE_BLOCK_BASS", "BLOCK_NOTE_BASS", "NOTE_BASS"), 0, 20, 8);
            timer(() -> SoundUtil.play(player, 0.5f, 0.7f,
                    "BLOCK_NOTE_BLOCK_SNARE", "BLOCK_NOTE_SNARE", "NOTE_SNARE_DRUM"), 10, 20, 8);
        }
    }

    // #25 Sound Scream
    public static class SoundScream extends AbstractScreamer {
        public SoundScream(JavaPlugin plugin) { super(plugin, ScreamerType.SOUND_SCREAM); }
        @Override
        public void execute(Player player) {
            int r = ThreadLocalRandom.current().nextInt(5);
            switch (r) {
                case 0: SoundUtil.playGhastScream(player, 2.0f); break;
                case 1: SoundUtil.playEndermanScream(player, 2.0f); break;
                case 2: SoundUtil.playWitherSpawn(player, 2.0f); break;
                case 3: SoundUtil.play(player, 2.0f, 0.3f,
                        "ENTITY_PHANTOM_DEATH", "ENTITY_GHAST_DEATH", "GHAST_DEATH"); break;
                case 4: SoundUtil.play(player, 2.0f, 0.5f,
                        "ENTITY_RAVAGER_ROAR", "ENTITY_ENDER_DRAGON_GROWL", "ENDERDRAGON_GROWL"); break;
            }
        }
    }

    // #26 Sound Steps
    public static class SoundSteps extends AbstractScreamer {
        public SoundSteps(JavaPlugin plugin) { super(plugin, ScreamerType.SOUND_STEPS); }
        @Override
        public void execute(Player player) {
            timer(() -> {
                SoundUtil.playSkeletonStep(player, 0.8f);
                SoundUtil.playScaryAmbient(player, 0.3f);
            }, 0, 15, 12);
            later(() -> SoundUtil.playGhastScream(player, 1.5f), 190);
        }
    }

    // #24 Sound Colossus
    public static class SoundColossus extends AbstractScreamer {
        public SoundColossus(JavaPlugin plugin) { super(plugin, ScreamerType.SOUND_COLOSSUS); }
        @Override
        public void execute(Player player) {
            CompatUtil.addPotion(player, 120, 0, "BLINDNESS");
            timer(() -> {
                SoundUtil.playIronGolemWalk(player, 1.5f);
            }, 0, 25, 5);
            later(() -> {
                SoundUtil.playExplosion(player, 1.0f);
                CompatUtil.removePotion(player, "BLINDNESS");
            }, 130);
        }
    }

    // #10 Elder Curse
    public static class ElderCurse extends AbstractScreamer {
        public ElderCurse(JavaPlugin plugin) { super(plugin, ScreamerType.ELDER_CURSE); }
        @Override
        public void execute(Player player) {
            SoundUtil.playElderGuardianCurse(player);
            CompatUtil.addPotion(player, 200, 2, "MINING_FATIGUE", "SLOW_DIGGING");
            SoundUtil.playScaryAmbient(player, 1.0f);
        }
    }
}
