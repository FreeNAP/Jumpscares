package com.github.jumpscares;

import com.github.jumpscares.command.JsCommand;
import com.github.jumpscares.command.ScareCommand;
import com.github.jumpscares.command.ScarePointCommand;
import com.github.jumpscares.listener.ScreamerListener;
import com.github.jumpscares.screamers.*;
import com.github.jumpscares.util.CompatUtil;
import com.github.jumpscares.util.MsgUtil;
import com.github.jumpscares.util.SoundUtil;
import com.github.jumpscares.util.VersionUtil;
import org.bukkit.plugin.java.JavaPlugin;

public class Jumpscares extends JavaPlugin {

    private ScreamerManager screamerManager;
    private ScarePointManager scarePointManager;

    @Override
    public void onEnable() {
        saveDefaultConfig();

        VersionUtil.init();
        SoundUtil.init();
        CompatUtil.init();
        MsgUtil.init(getConfig());

        screamerManager = new ScreamerManager(this);
        scarePointManager = new ScarePointManager(this, screamerManager);

        registerScreamers();
        scarePointManager.load();

        // Commands
        JsCommand jsCmd = new JsCommand(this);
        getCommand("js").setExecutor(jsCmd);
        getCommand("js").setTabCompleter(jsCmd);

        ScareCommand scareCmd = new ScareCommand(this);
        getCommand("scare").setExecutor(scareCmd);
        getCommand("scare").setTabCompleter(scareCmd);

        ScarePointCommand spCmd = new ScarePointCommand(this);
        getCommand("scarepoint").setExecutor(spCmd);
        getCommand("scarepoint").setTabCompleter(spCmd);

        // Listeners
        getServer().getPluginManager().registerEvents(new ScreamerListener(this), this);

        // Start auto-scare
        screamerManager.startAutoScare();
        scarePointManager.startChecking();

        getLogger().info("Jumpscares v" + getDescription().getVersion() + " enabled! "
                + screamerManager.getRegisteredTypes().size() + " screamers loaded.");
        getLogger().info("Server version: 1." + VersionUtil.getMajor() + "." + VersionUtil.getMinor());
    }

    @Override
    public void onDisable() {
        screamerManager.cleanup();
        scarePointManager.cleanup();
        getLogger().info("Jumpscares disabled.");
    }

    public void reload() {
        reloadConfig();
        MsgUtil.init(getConfig());
        screamerManager.stopAutoScare();
        scarePointManager.stopChecking();
        scarePointManager.load();
        screamerManager.startAutoScare();
        scarePointManager.startChecking();
    }

    public ScreamerManager getScreamerManager() {
        return screamerManager;
    }

    public ScarePointManager getScarePointManager() {
        return scarePointManager;
    }

    private void registerScreamers() {
        // Sound screamers
        screamerManager.register(new SoundScreamers.CreepyLaugh(this));
        screamerManager.register(new SoundScreamers.FuneralMarch(this));
        screamerManager.register(new SoundScreamers.SoundScream(this));
        screamerManager.register(new SoundScreamers.SoundSteps(this));
        screamerManager.register(new SoundScreamers.SoundColossus(this));
        screamerManager.register(new SoundScreamers.ElderCurse(this));

        // Entity screamers
        screamerManager.register(new EntityScreamers.AngryWolves(this));
        screamerManager.register(new EntityScreamers.BatOnHead(this));
        screamerManager.register(new EntityScreamers.BurningSkull(this));
        screamerManager.register(new EntityScreamers.CrazyGuy(this));
        screamerManager.register(new EntityScreamers.CreepyStatue(this));
        screamerManager.register(new EntityScreamers.DontTurnAround(this));
        screamerManager.register(new EntityScreamers.FakeCreeper(this));
        screamerManager.register(new EntityScreamers.FallingSpiders(this));
        screamerManager.register(new EntityScreamers.LookAtEnder(this));
        screamerManager.register(new EntityScreamers.SpinningMobs(this));
        screamerManager.register(new EntityScreamers.TheyAreWatching(this));
        screamerManager.register(new EntityScreamers.TrapMob(this));
        screamerManager.register(new EntityScreamers.WatchingMobs(this));
        screamerManager.register(new EntityScreamers.WeepingAngel(this));
        screamerManager.register(new EntityScreamers.FakeSkeleton(this));
        screamerManager.register(new EntityScreamers.ScaryPlayer(this));

        // Environment screamers
        screamerManager.register(new EnvironmentScreamers.AngryChest(this));
        screamerManager.register(new EnvironmentScreamers.Darkness(this));
        screamerManager.register(new EnvironmentScreamers.FakeLava(this));
        screamerManager.register(new EnvironmentScreamers.FakeTNT(this));
        screamerManager.register(new EnvironmentScreamers.ScaryFireworks(this));
        screamerManager.register(new EnvironmentScreamers.LightningScare(this));
        screamerManager.register(new EnvironmentScreamers.SomethingInside(this));
        screamerManager.register(new EnvironmentScreamers.WelcomeHome(this));
        screamerManager.register(new EnvironmentScreamers.WindowsCrasher(this));
        screamerManager.register(new EnvironmentScreamers.PoltergeistDoors(this));
        screamerManager.register(new EnvironmentScreamers.PoltergeistLight(this));

        // Player effect screamers
        screamerManager.register(new PlayerEffectScreamers.FakeDamage(this));
        screamerManager.register(new PlayerEffectScreamers.LookDown(this));
        screamerManager.register(new PlayerEffectScreamers.PumpkinHelmet(this));
        screamerManager.register(new PlayerEffectScreamers.PushingMob(this));
        screamerManager.register(new PlayerEffectScreamers.SpinningPlayer(this));
        screamerManager.register(new PlayerEffectScreamers.ToTheHeaven(this));
        screamerManager.register(new PlayerEffectScreamers.FakeWarden(this));
        screamerManager.register(new PlayerEffectScreamers.ImageScreamer(this));
    }
}
