package dev.rengin.playercull;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class PlayerCullConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("playercull.json");
    public boolean enabled = true;
    public double renderDistance = 256.0;
    public int maxVisiblePlayers = 24;
    public boolean presetsEnabled = true;
    public List<DistancePreset> presets = new ArrayList<>(List.of(
            new DistancePreset(64, 10), new DistancePreset(128, 8), new DistancePreset(256, 6)));
    public List<WhitelistEntry> whitelist = new ArrayList<>();
    private static PlayerCullConfig INSTANCE = new PlayerCullConfig();

    public static final class DistancePreset {
        public int distance;
        public int maxPlayers;
        public DistancePreset(int distance, int maxPlayers) {
            this.distance = distance;
            this.maxPlayers = maxPlayers;
        }
    }

    public static final class WhitelistEntry {
        public String name;
        public int maxDistance;
        public WhitelistEntry(String name, int maxDistance) {
            this.name = name;
            this.maxDistance = maxDistance;
        }
    }

    private PlayerCullConfig() {}
    public static PlayerCullConfig get() { return INSTANCE; }

    public static void load() {
        try {
            if (Files.exists(FILE)) {
                String json = Files.readString(FILE);
                JsonObject root = JsonParser.parseString(json).getAsJsonObject();
                // Older config files predate the optional preset mode. Preserve the
                // intended default (enabled) instead of letting Gson supply false.
                if (!root.has("presetsEnabled") || root.get("presetsEnabled").isJsonNull()) {
                    root.addProperty("presetsEnabled", true);
                }
                PlayerCullConfig loaded = GSON.fromJson(root, PlayerCullConfig.class);
                if (loaded != null) INSTANCE = loaded;
            } else save();
        } catch (Exception exception) {
            PlayerCull.LOGGER.error("Could not load config; using defaults.", exception);
            INSTANCE = new PlayerCullConfig();
        }
        INSTANCE.sanitize();
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, GSON.toJson(INSTANCE));
        } catch (IOException exception) {
            PlayerCull.LOGGER.error("Could not save config.", exception);
        }
    }

    public void setEnabled(boolean value) { enabled = value; save(); }
    public void setRenderDistance(double value) { renderDistance = Math.max(8, Math.min(512, value)); save(); }
    public void setMaxVisiblePlayers(int value) { maxVisiblePlayers = Math.max(1, Math.min(200, value)); save(); }

    public void sanitize() {
        if (!Double.isFinite(renderDistance)) renderDistance = 256;
        renderDistance = Math.max(8, Math.min(512, renderDistance));
        maxVisiblePlayers = Math.max(1, Math.min(200, maxVisiblePlayers));
        if (presets == null) presets = new ArrayList<>();
        if (whitelist == null) whitelist = new ArrayList<>();
        presets.removeIf(p -> p == null);
        whitelist.removeIf(p -> p == null || p.name == null || p.name.isBlank());
        for (DistancePreset preset : presets) {
            preset.distance = Math.max(8, Math.min(512, preset.distance));
            preset.maxPlayers = Math.max(1, Math.min(200, preset.maxPlayers));
        }
        for (WhitelistEntry entry : whitelist)
            entry.maxDistance = Math.max(0, Math.min(512, entry.maxDistance));
    }

    // Select the narrowest preset that contains the distance.
    // Preset order does not matter; duplicate thresholds use the strictest player limit.
    public int bandFor(double distance) {
        int selected = -1;
        int nearestThreshold = Integer.MAX_VALUE;
        int strictestLimit = Integer.MAX_VALUE;
        for (int i = 0; i < presets.size(); i++) {
            DistancePreset preset = presets.get(i);
            int threshold = preset.distance;
            if (distance > threshold) continue;

            if (threshold < nearestThreshold
                    || (threshold == nearestThreshold && preset.maxPlayers < strictestLimit)) {
                nearestThreshold = threshold;
                strictestLimit = preset.maxPlayers;
                selected = i;
            }
        }
        return selected;
    }

    public void addPreset() {
        if (presets.size() >= 16) return;
        int maxDistance = presets.stream().mapToInt(p -> p.distance).max().orElse(32);
        if (maxDistance >= 512) return;
        presets.add(new DistancePreset(Math.min(512, maxDistance + 32), 5));
        save();
    }
    public void removePreset(int index) {
        if (presets.size() > 1 && index >= 0 && index < presets.size()) {
            presets.remove(index);
            save();
        }
    }
    public void addWhitelist(String name) {
        if (name == null || name.isBlank()) return;
        String clean = name.trim();
        if (clean.length() > 16) clean = clean.substring(0, 16);
        final String normalized = clean;
        whitelist.removeIf(entry -> entry.name.equalsIgnoreCase(normalized));
        whitelist.add(new WhitelistEntry(clean, 0));
        save();
    }
}