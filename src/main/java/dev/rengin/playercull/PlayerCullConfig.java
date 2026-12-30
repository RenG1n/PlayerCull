package dev.rengin.playercull;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public final class PlayerCullConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("playercull.json");
    public boolean enabled = true;
    public double renderDistance = 256.0;
    public int maxVisiblePlayers = 24;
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
        // 0 means always visible; otherwise the player is visible up to this distance.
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
                PlayerCullConfig loaded = GSON.fromJson(Files.readString(FILE), PlayerCullConfig.class);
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

    public void setEnabled(boolean enabled) { this.enabled = enabled; save(); }
    public void setRenderDistance(double distance) {
        this.renderDistance = Math.max(8, Math.min(512, distance));
        save();
    }
    public void setMaxVisiblePlayers(int count) {
        maxVisiblePlayers = Math.max(1, Math.min(200, count));
        save();
    }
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
            preset.maxPlayers = Math.max(0, Math.min(200, preset.maxPlayers));
        }
        presets.sort(Comparator.comparingInt(p -> p.distance));
        for (WhitelistEntry entry : whitelist)
            entry.maxDistance = Math.max(0, Math.min(512, entry.maxDistance));
    }
    public int bandFor(double distance) {
        for (int i = 0; i < presets.size(); i++)
            if (distance <= presets.get(i).distance) return i;
        return -1;
    }
    public void addPreset() {
        if (!presets.isEmpty() && presets.get(presets.size() - 1).distance >= 512) return;
        int distance = presets.isEmpty() ? 64 : Math.min(512, presets.get(presets.size() - 1).distance + 32);
        presets.add(new DistancePreset(distance, 5));
        sanitize(); save();
    }
    public void removeLastPreset() {
        if (presets.size() > 1) presets.remove(presets.size() - 1);
        save();
    }
    public void addWhitelist(String name, int maxDistance) {
        if (name == null || name.isBlank()) return;
        whitelist.removeIf(entry -> entry.name.equalsIgnoreCase(name.trim()));
        whitelist.add(new WhitelistEntry(name.trim(), maxDistance));
        save();
    }
}
