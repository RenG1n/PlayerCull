package dev.rengin.playercull;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public final class PlayerCullConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("playercull.json");
    public boolean enabled = true;
    public double renderDistance = 64.0;
    private static PlayerCullConfig INSTANCE = new PlayerCullConfig();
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
    public void setRenderDistance(double distance) { this.renderDistance = distance; sanitize(); save(); }
    private void sanitize() {
        if (!Double.isFinite(renderDistance)) renderDistance = 64.0;
        renderDistance = Math.round(Math.max(8.0, Math.min(512.0, renderDistance)));
    }
}
