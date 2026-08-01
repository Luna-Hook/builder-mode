package com.buildermode;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.Set;

public class BuilderModePlugin extends JavaPlugin {

    private static BuilderModePlugin instance;
    private BuilderManager builderManager;
    private TrackManager trackManager;
    private final Set<String> activeBuilderModes = new HashSet<>();

    @Override
    public void onEnable() {
        instance = this;

        builderManager = new BuilderManager(this);
        builderManager.load();

        trackManager = new TrackManager(this);
        trackManager.load();

        getCommand("buildermode").setExecutor(new BuilderModeCommand(this));
        getCommand("buildermode").setTabCompleter(new BuilderModeCommand(this));
        getCommand("bmt").setExecutor(new ToggleCommand(this));

        getServer().getPluginManager().registerEvents(new PlayerListener(this), this);

        getLogger().info("BuilderMode enabled!");
    }

    @Override
    public void onDisable() {
        for (String playerName : activeBuilderModes) {
            Player player = Bukkit.getPlayerExact(playerName);
            if (player != null && player.isOnline()) {
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "lp user " + playerName + " permission unset essentials.fly");
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "lp user " + playerName + " permission unset dupeplus.dupe");
                Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "effect clear " + playerName);
            }
        }
        activeBuilderModes.clear();
        trackManager.save();
        builderManager.save();
        getLogger().info("BuilderMode disabled!");
    }

    public void enableBuilderMode(Player player) {
        String name = player.getName();
        String lowerName = name.toLowerCase();

        if (activeBuilderModes.contains(lowerName)) return;

        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "lp user " + name + " permission set essentials.fly");
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "lp user " + name + " permission set dupeplus.dupe");
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "effect give " + name + " minecraft:haste infinite 253 false");
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "effect give " + name + " minecraft:water_breathing infinite 253 false");

        activeBuilderModes.add(lowerName);
        trackManager.recordEnable(name);

        player.playerListName(MiniMessage.miniMessage().deserialize("<gold>[BM] </gold><white>" + name + "</white>"));

        Bukkit.broadcast(MiniMessage.miniMessage().deserialize("<gray>" + name + " went into builder mode.</gray>"));
    }

    public void disableBuilderMode(Player player) {
        String name = player.getName();
        String lowerName = name.toLowerCase();

        if (!activeBuilderModes.contains(lowerName)) return;

        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "lp user " + name + " permission unset essentials.fly");
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "lp user " + name + " permission unset dupeplus.dupe");
        Bukkit.dispatchCommand(Bukkit.getConsoleSender(), "effect clear " + name);

        activeBuilderModes.remove(lowerName);
        trackManager.recordDisable(name);

        player.playerListName(Component.text(name));

        Bukkit.broadcast(MiniMessage.miniMessage().deserialize("<gray>" + name + " left builder mode.</gray>"));
    }

    public boolean isInBuilderMode(Player player) {
        return activeBuilderModes.contains(player.getName().toLowerCase());
    }

    public boolean isInBuilderMode(String playerName) {
        return activeBuilderModes.contains(playerName.toLowerCase());
    }

    public static BuilderModePlugin getInstance() {
        return instance;
    }

    public BuilderManager getBuilderManager() {
        return builderManager;
    }

    public TrackManager getTrackManager() {
        return trackManager;
    }

    public Set<String> getActiveBuilderModes() {
        return activeBuilderModes;
    }
}
