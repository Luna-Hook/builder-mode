package com.buildermode;

import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BuilderManager {

    private final BuilderModePlugin plugin;
    private final Map<String, String> builders = new HashMap<>();
    private File file;

    public BuilderManager(BuilderModePlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        file = new File(plugin.getDataFolder(), "builders.yml");
        if (!file.exists()) {
            file.getParentFile().mkdirs();
            try {
                file.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Failed to create builders.yml: " + e.getMessage());
            }
        }
        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        List<String> list = config.getStringList("builders");
        builders.clear();
        for (String name : list) {
            builders.put(name.toLowerCase(), name);
        }
    }

    public void save() {
        if (file == null) return;
        YamlConfiguration config = new YamlConfiguration();
        config.set("builders", new ArrayList<>(builders.values()));
        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save builders.yml: " + e.getMessage());
        }
    }

    public boolean isBuilder(String playerName) {
        return builders.containsKey(playerName.toLowerCase());
    }

    public boolean addBuilder(String playerName) {
        String lower = playerName.toLowerCase();
        if (builders.containsKey(lower)) return false;
        builders.put(lower, playerName);
        save();
        return true;
    }

    public boolean removeBuilder(String playerName) {
        String lower = playerName.toLowerCase();
        if (!builders.containsKey(lower)) return false;
        builders.remove(lower);
        save();
        return true;
    }

    public Set<String> getBuilders() {
        return new HashSet<>(builders.values());
    }
}
