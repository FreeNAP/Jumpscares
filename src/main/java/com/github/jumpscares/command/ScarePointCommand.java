package com.github.jumpscares.command;

import com.github.jumpscares.Jumpscares;
import com.github.jumpscares.ScarePoint;
import com.github.jumpscares.ScreamerType;
import com.github.jumpscares.util.MsgUtil;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.*;
import java.util.stream.Collectors;

public class ScarePointCommand implements CommandExecutor, TabCompleter {

    private final Jumpscares plugin;

    public ScarePointCommand(Jumpscares plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!sender.hasPermission("JumpScares.scarepoints")) {
            MsgUtil.send(sender, "no-permissions");
            return true;
        }

        if (args.length == 0) {
            sender.sendMessage(MsgUtil.color("&e/scarepoint create <screamer> <radius> <mode>"));
            sender.sendMessage(MsgUtil.color("&e/scarepoint list"));
            sender.sendMessage(MsgUtil.color("&e/scarepoint remove <id>"));
            return true;
        }

        switch (args[0].toLowerCase()) {
            case "create":
                if (!(sender instanceof Player)) {
                    MsgUtil.send(sender, "players-only");
                    return true;
                }
                if (args.length < 4) {
                    sender.sendMessage(MsgUtil.color("&eUsage: /scarepoint create <screamer> <radius> <enter|stay>"));
                    return true;
                }
                ScreamerType type = ScreamerType.fromName(args[1]);
                if (type == null) {
                    MsgUtil.send(sender, "no-such-screamer");
                    return true;
                }
                double radius;
                try { radius = Double.parseDouble(args[2]); }
                catch (NumberFormatException e) {
                    sender.sendMessage(MsgUtil.color("&cInvalid radius: " + args[2]));
                    return true;
                }
                ScarePoint.Mode mode;
                try { mode = ScarePoint.Mode.valueOf(args[3].toUpperCase()); }
                catch (IllegalArgumentException e) {
                    MsgUtil.send(sender, "scarepoints.no-such-mode");
                    return true;
                }

                Player player = (Player) sender;
                ScarePoint created = plugin.getScarePointManager().create(
                        player.getLocation(), type, radius, mode);
                MsgUtil.send(sender, "scarepoints.created");
                sender.sendMessage(MsgUtil.color("&7ID: &e" + created.getId()));
                break;

            case "list":
                List<ScarePoint> points = plugin.getScarePointManager().getPoints();
                if (points.isEmpty()) {
                    MsgUtil.send(sender, "scarepoints.list-empty");
                    return true;
                }
                sender.sendMessage(MsgUtil.color("&6=== Scarepoints ==="));
                for (ScarePoint p : points) {
                    sender.sendMessage(MsgUtil.color(String.format(
                            "&e#%d &7- &f%s &7r=%.1f &7mode=%s &7at %s (%.0f, %.0f, %.0f)",
                            p.getId(), p.getScreamerType().name(),
                            p.getRadius(), p.getMode().name(),
                            p.getLocation().getWorld().getName(),
                            p.getLocation().getX(), p.getLocation().getY(), p.getLocation().getZ()
                    )));
                }
                break;

            case "remove":
                if (args.length < 2) {
                    sender.sendMessage(MsgUtil.color("&eUsage: /scarepoint remove <id>"));
                    return true;
                }
                int id;
                try { id = Integer.parseInt(args[1]); }
                catch (NumberFormatException e) {
                    sender.sendMessage(MsgUtil.color("&cInvalid ID: " + args[1]));
                    return true;
                }
                if (plugin.getScarePointManager().remove(id)) {
                    MsgUtil.send(sender, "scarepoints.removed");
                } else {
                    sender.sendMessage(MsgUtil.color("&cScarepoint #" + id + " not found."));
                }
                break;

            default:
                sender.sendMessage(MsgUtil.color("&cUnknown subcommand: " + args[0]));
        }
        return true;
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (!sender.hasPermission("JumpScares.scarepoints")) return Collections.emptyList();

        if (args.length == 1) {
            return filter(Arrays.asList("create", "list", "remove"), args[0]);
        }
        if (args.length == 2) {
            if (args[0].equalsIgnoreCase("create")) {
                List<String> types = new ArrayList<>();
                for (ScreamerType t : ScreamerType.values()) types.add(t.name().toLowerCase());
                return filter(types, args[1]);
            }
            if (args[0].equalsIgnoreCase("remove")) {
                List<String> ids = new ArrayList<>();
                for (ScarePoint p : plugin.getScarePointManager().getPoints()) {
                    ids.add(String.valueOf(p.getId()));
                }
                return filter(ids, args[1]);
            }
        }
        if (args.length == 3 && args[0].equalsIgnoreCase("create")) {
            return filter(Arrays.asList("5", "10", "15", "20"), args[2]);
        }
        if (args.length == 4 && args[0].equalsIgnoreCase("create")) {
            return filter(Arrays.asList("enter", "stay"), args[3]);
        }
        return Collections.emptyList();
    }

    private List<String> filter(List<String> options, String prefix) {
        return options.stream()
                .filter(s -> s.toLowerCase().startsWith(prefix.toLowerCase()))
                .collect(Collectors.toList());
    }
}
