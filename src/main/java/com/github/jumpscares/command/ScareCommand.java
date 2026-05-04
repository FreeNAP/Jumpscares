package com.github.jumpscares.command;

import com.github.jumpscares.Jumpscares;
import com.github.jumpscares.ScreamerType;
import com.github.jumpscares.util.MsgUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.stream.Collectors;

public class ScareCommand implements CommandExecutor, TabCompleter {

    private final Jumpscares plugin;

    public ScareCommand(Jumpscares plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("JumpScares.scare")) {
            MsgUtil.send(sender, "no-permissions");
            return true;
        }

        if (args.length < 2) {
            sender.sendMessage(MsgUtil.color("&eUsage: /scare <player|*> <screamer>"));
            return true;
        }

        String screamerName = args[1];
        ScreamerType type = ScreamerType.fromName(screamerName);
        if (type == null) {
            MsgUtil.send(sender, "no-such-screamer");
            return true;
        }

        if (!sender.hasPermission("JumpScares.scare.*") &&
            !sender.hasPermission("JumpScares.scare." + type.name().toLowerCase())) {
            MsgUtil.send(sender, "no-screamer-access");
            return true;
        }

        if (args[0].equals("*")) {
            for (Player p : Bukkit.getOnlinePlayers()) {
                plugin.getScreamerManager().scare(p, type);
            }
            MsgUtil.send(sender, "all-players-were-scared", "", type.getDisplayName());
        } else {
            Player target = Bukkit.getPlayer(args[0]);
            if (target == null) {
                MsgUtil.send(sender, "no-such-player");
                return true;
            }
            plugin.getScreamerManager().scare(target, type);
            MsgUtil.send(sender, "player-scared", target.getName(), type.getDisplayName());
        }

        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("JumpScares.scare")) return Collections.emptyList();

        if (args.length == 1) {
            List<String> names = new ArrayList<>();
            names.add("*");
            for (Player p : Bukkit.getOnlinePlayers()) names.add(p.getName());
            return filter(names, args[0]);
        }
        if (args.length == 2) {
            List<String> types = new ArrayList<>();
            for (ScreamerType t : plugin.getScreamerManager().getRegisteredTypes()) {
                types.add(t.name().toLowerCase());
            }
            return filter(types, args[1]);
        }
        return Collections.emptyList();
    }

    private List<String> filter(List<String> options, String prefix) {
        return options.stream()
                .filter(s -> s.toLowerCase().startsWith(prefix.toLowerCase()))
                .collect(Collectors.toList());
    }
}
