package com.buildermode;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class TrackManager {

    private final BuilderModePlugin plugin;
    private final Map<String, List<Session>> sessions = new ConcurrentHashMap<>();
    private File file;

    public TrackManager(BuilderModePlugin plugin) {
        this.plugin = plugin;
    }

    public void load() {
        file = new File(plugin.getDataFolder(), "trackdata.yml");
        if (!file.exists()) {
            file.getParentFile().mkdirs();
            try {
                file.createNewFile();
            } catch (IOException e) {
                plugin.getLogger().severe("Failed to create trackdata.yml: " + e.getMessage());
            }
        }
        YamlConfiguration config = YamlConfiguration.loadConfiguration(file);
        ConfigurationSection section = config.getConfigurationSection("players");
        sessions.clear();
        if (section != null) {
            for (String key : section.getKeys(false)) {
                List<?> rawSessions = section.getList(key);
                if (rawSessions != null) {
                    List<Session> playerSessions = new ArrayList<>();
                    for (Object obj : rawSessions) {
                        if (obj instanceof Map) {
                            @SuppressWarnings("unchecked")
                            Map<String, Object> map = (Map<String, Object>) obj;
                            long start = ((Number) map.get("start")).longValue();
                            long end = map.containsKey("end") ? ((Number) map.get("end")).longValue() : 0;
                            playerSessions.add(new Session(start, end));
                        }
                    }
                    sessions.put(key, playerSessions);
                }
            }
        }
    }

    public void save() {
        if (file == null) return;
        YamlConfiguration config = new YamlConfiguration();
        for (Map.Entry<String, List<Session>> entry : sessions.entrySet()) {
            List<Map<String, Object>> serialized = new ArrayList<>();
            for (Session session : entry.getValue()) {
                Map<String, Object> map = new HashMap<>();
                map.put("start", session.start);
                if (session.end > 0) {
                    map.put("end", session.end);
                }
                serialized.add(map);
            }
            config.set("players." + entry.getKey(), serialized);
        }
        try {
            config.save(file);
        } catch (IOException e) {
            plugin.getLogger().severe("Failed to save trackdata.yml: " + e.getMessage());
        }
    }

    public void recordEnable(String playerName) {
        String key = playerName.toLowerCase();
        sessions.computeIfAbsent(key, k -> new ArrayList<>()).add(new Session(System.currentTimeMillis(), 0));
        save();
    }

    public void recordDisable(String playerName) {
        String key = playerName.toLowerCase();
        List<Session> playerSessions = sessions.get(key);
        if (playerSessions == null || playerSessions.isEmpty()) return;
        Session last = playerSessions.get(playerSessions.size() - 1);
        if (last.end == 0) {
            last.end = System.currentTimeMillis();
            save();
        }
    }

    public TrackResult getTrackedTime(String playerName) {
        String key = playerName.toLowerCase();
        List<Session> playerSessions = sessions.get(key);
        if (playerSessions == null) return new TrackResult(0, 0, 0, 0);

        long now = System.currentTimeMillis();
        long oneDayAgo = now - 24L * 60 * 60 * 1000;
        long oneWeekAgo = now - 7L * 24 * 60 * 60 * 1000;

        long lastDayMs = 0;
        long lastWeekMs = 0;

        for (Session session : playerSessions) {
            long end = session.end > 0 ? session.end : now;
            long start = session.start;

            if (end < oneWeekAgo) continue;

            if (end > oneDayAgo) {
                long effectiveStart = Math.max(start, oneDayAgo);
                lastDayMs += (end - effectiveStart);
            }

            long effectiveStart = Math.max(start, oneWeekAgo);
            long effectiveEnd = end;
            lastWeekMs += (effectiveEnd - effectiveStart);
        }

        return new TrackResult(
            lastDayMs / (60L * 60 * 1000),
            (lastDayMs % (60L * 60 * 1000)) / (60L * 1000),
            lastWeekMs / (60L * 60 * 1000),
            (lastWeekMs % (60L * 60 * 1000)) / (60L * 1000)
        );
    }

    public static class Session {
        long start;
        long end;

        public Session(long start, long end) {
            this.start = start;
            this.end = end;
        }
    }

    public static class TrackResult {
        public long lastDayHours;
        public long lastDayMinutes;
        public long lastWeekHours;
        public long lastWeekMinutes;

        public TrackResult(long lastDayHours, long lastDayMinutes, long lastWeekHours, long lastWeekMinutes) {
            this.lastDayHours = lastDayHours;
            this.lastDayMinutes = lastDayMinutes;
            this.lastWeekHours = lastWeekHours;
            this.lastWeekMinutes = lastWeekMinutes;
        }
    }
}
