package com.buildermode;

import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class BuilderModeCommand implements CommandExecutor, TabCompleter {

    private final BuilderModePlugin plugin;
    private static final List<String> SUBCOMMANDS = Arrays.asList("list", "addbuilder", "removebuilder", "toggle", "enable", "disable", "track");

    public BuilderModeCommand(BuilderModePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (args.length == 0) {
            sender.sendMessage("§6§lBuilderMode Commands:");
            sender.sendMessage("§6/bm list §7- List all builders");
            sender.sendMessage("§6/bm addbuilder <player> §7- Add a builder");
            sender.sendMessage("§6/bm removebuilder <player> §7- Remove a builder");
            sender.sendMessage("§6/bm toggle §7- Toggle builder mode");
            sender.sendMessage("§6/bm enable §7- Enable builder mode");
            sender.sendMessage("§6/bm disable §7- Disable builder mode");
            sender.sendMessage("§6/bm track <player> §7- Track builder mode time");
            return true;
        }

        String sub = args[0].toLowerCase();

        switch (sub) {
            case "list" -> handleList(sender);
            case "addbuilder" -> handleAddBuilder(sender, args);
            case "removebuilder" -> handleRemoveBuilder(sender, args);
            case "toggle" -> handleToggle(sender);
            case "enable" -> handleEnable(sender);
            case "disable" -> handleDisable(sender);
            case "track" -> handleTrack(sender, args);
            default -> sender.sendMessage("§cUnknown subcommand. Use /bm for help.");
        }
        return true;
    }

    private void handleList(CommandSender sender) {
        var builders = plugin.getBuilderManager().getBuilders();
        if (builders.isEmpty()) {
            sender.sendMessage("§7There are no builders yet.");
            return;
        }
        sender.sendMessage("§6§lBuilders (§r§6" + builders.size() + "§6§l):");
        sender.sendMessage("§7" + String.join(", ", builders));
    }

    private void handleAddBuilder(CommandSender sender, String[] args) {
        if (!sender.isOp()) {
            sender.sendMessage("§cYou don't have permission to use this command.");
            return;
        }
        if (args.length < 2) {
            sender.sendMessage("§cUsage: /bm addbuilder <player>");
            return;
        }
        String name = args[1];
        if (plugin.getBuilderManager().addBuilder(name)) {
            sender.sendMessage("§aAdded " + name + " to builders.");
        } else {
            sender.sendMessage("§c" + name + " is already a builder.");
        }
    }

    private void handleRemoveBuilder(CommandSender sender, String[] args) {
        if (!sender.isOp()) {
            sender.sendMessage("§cYou don't have permission to use this command.");
            return;
        }
        if (args.length < 2) {
            sender.sendMessage("§cUsage: /bm removebuilder <player>");
            return;
        }
        String name = args[1];
        if (plugin.getBuilderManager().removeBuilder(name)) {
            sender.sendMessage("§aRemoved " + name + " from builders.");
        } else {
            sender.sendMessage("§c" + name + " is not a builder.");
        }
    }

    private void handleToggle(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cOnly players can use this command.");
            return;
        }
        if (!plugin.getBuilderManager().isBuilder(player.getName())) {
            player.sendMessage("§cYou are not a builder.");
            return;
        }
        if (plugin.isInBuilderMode(player)) {
            plugin.disableBuilderMode(player);
        } else {
            plugin.enableBuilderMode(player);
        }
    }

    private void handleEnable(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cOnly players can use this command.");
            return;
        }
        if (!plugin.getBuilderManager().isBuilder(player.getName())) {
            player.sendMessage("§cYou are not a builder.");
            return;
        }
        if (plugin.isInBuilderMode(player)) {
            player.sendMessage("§cYou are already in builder mode.");
            return;
        }
        plugin.enableBuilderMode(player);
    }

    private void handleDisable(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cOnly players can use this command.");
            return;
        }
        if (!plugin.getBuilderManager().isBuilder(player.getName())) {
            player.sendMessage("§cYou are not a builder.");
            return;
        }
        if (!plugin.isInBuilderMode(player)) {
            player.sendMessage("§cYou are not in builder mode.");
            return;
        }
        plugin.disableBuilderMode(player);
    }

    private void handleTrack(CommandSender sender, String[] args) {
        if (args.length < 2) {
            sender.sendMessage("§cUsage: /bm track <player>");
            return;
        }
        String name = args[1];
        TrackManager.TrackResult result = plugin.getTrackManager().getTrackedTime(name);
        sender.sendMessage("§6§lBuilder Mode Time for §r§6" + name + "§6§l:");
        sender.sendMessage("§7Last 24 hours: §6" + result.lastDayHours + "h " + result.lastDayMinutes + "m");
        sender.sendMessage("§7Last 7 days: §6" + result.lastWeekHours + "h " + result.lastWeekMinutes + "m");
    }

    @Override
    public List<String> onTabComplete(@NotNull CommandSender sender, @NotNull Command command, @NotNull String alias, @NotNull String[] args) {
        if (args.length == 1) {
            return SUBCOMMANDS.stream()
                .filter(s -> s.startsWith(args[0].toLowerCase()))
                .collect(Collectors.toList());
        }
        if (args.length == 2) {
            String sub = args[0].toLowerCase();
            if (sub.equals("addbuilder") || sub.equals("track")) {
                return Bukkit.getOnlinePlayers().stream()
                    .map(Player::getName)
                    .filter(n -> n.toLowerCase().startsWith(args[1].toLowerCase()))
                    .collect(Collectors.toList());
            }
            if (sub.equals("removebuilder")) {
                return plugin.getBuilderManager().getBuilders().stream()
                    .filter(n -> n.toLowerCase().startsWith(args[1].toLowerCase()))
                    .collect(Collectors.toList());
            }
        }
        return List.of();
    }
}
