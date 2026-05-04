package com.github.jumpscares.command;

import com.github.jumpscares.Jumpscares;
import com.github.jumpscares.util.MsgUtil;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class JsCommand implements CommandExecutor, TabCompleter {

    private final Jumpscares plugin;

    public JsCommand(Jumpscares plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("JumpScares.manage")) {
            MsgUtil.send(sender, "no-permissions");
            return true;
        }

        if (args.length == 0) {
            sender.sendMessage(MsgUtil.color("&6=== Jumpscares Commands ==="));
            sender.sendMessage(MsgUtil.color("&e/js reload &7- Reload the plugin"));
            sender.sendMessage(MsgUtil.color("&e/js toggle [player] &7- Toggle screamers"));
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "reload":
                if (!sender.hasPermission("JumpScares.manage.reload")) {
                    MsgUtil.send(sender, "no-permissions");
                    return true;
                }
                plugin.reload();
                MsgUtil.send(sender, "plugin-reloaded");
                break;

            case "toggle":
                Player target;
                if (args.length >= 2) {
                    if (!sender.hasPermission("JumpScares.manage.toggle.others")) {
                        MsgUtil.send(sender, "cant-toggle-for-others");
                        return true;
                    }
                    target = Bukkit.getPlayer(args[1]);
                    if (target == null) {
                        MsgUtil.send(sender, "no-such-player");
                        return true;
                    }
                } else {
                    if (!sender.hasPermission("JumpScares.manage.toggle")) {
                        MsgUtil.send(sender, "no-permissions");
                        return true;
                    }
                    if (!(sender instanceof Player)) {
                        MsgUtil.send(sender, "players-only");
                        return true;
                    }
                    target = (Player) sender;
                }

                boolean enabled = plugin.getScreamerManager().togglePlayer(target.getUniqueId());
                MsgUtil.send(sender, enabled ? "screamers-enabled" : "screamers-disabled");
                break;

            default:
                sender.sendMessage(MsgUtil.color("&cUnknown subcommand: " + args[0]));
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("JumpScares.manage")) return Collections.emptyList();

        if (args.length == 1) {
            return filter(Arrays.asList("reload", "toggle"), args[0]);
        }
        if (args.length == 2 && args[0].equalsIgnoreCase("toggle")) {
            return null; // player names
        }
        return Collections.emptyList();
    }

    private List<String> filter(List<String> options, String prefix) {
        return options.stream()
                .filter(s -> s.toLowerCase().startsWith(prefix.toLowerCase()))
                .collect(Collectors.toList());
    }
}
