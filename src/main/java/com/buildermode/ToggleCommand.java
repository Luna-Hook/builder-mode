package com.buildermode;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.jetbrains.annotations.NotNull;

public class ToggleCommand implements CommandExecutor {

    private final BuilderModePlugin plugin;

    public ToggleCommand(BuilderModePlugin plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(@NotNull CommandSender sender, @NotNull Command command, @NotNull String label, @NotNull String[] args) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage("§cOnly players can use this command.");
            return true;
        }
        if (!plugin.getBuilderManager().isBuilder(player.getName())) {
            player.sendMessage("§cYou are not a builder.");
            return true;
        }
        if (plugin.isInBuilderMode(player)) {
            plugin.disableBuilderMode(player);
        } else {
            plugin.enableBuilderMode(player);
        }
        return true;
    }
}
