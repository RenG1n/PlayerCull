package dev.rengin.playercull;

import net.minecraft.util.Util;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class PlayerCullConfigScreen extends Screen {
    private final Screen parent;
    private int selectedPreset;
    private int selectedWhitelist;
    private EditBox playerName;

    public PlayerCullConfigScreen(Screen parent) {
        super(Component.translatable("screen.playercull.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        PlayerCullConfig config = PlayerCullConfig.get();
        int x = width / 2;
        int y = Math.max(8, height / 2 - 145);
        selectedPreset = Math.min(selectedPreset, Math.max(0, config.presets.size() - 1));
        selectedWhitelist = Math.min(selectedWhitelist, Math.max(0, config.whitelist.size() - 1));

        addRenderableWidget(Button.builder(Component.translatable("screen.playercull.github"), b ->
                Util.getPlatform().openUri("https://github.com/RenG1n/PlayerCull"))
                .bounds(width - 112, 8, 104, 20).build());

        addRenderableWidget(Button.builder(toggleLabel(config.enabled), b -> {
            config.setEnabled(!config.enabled);
            b.setMessage(toggleLabel(config.enabled));
        }).bounds(x - 100, y, 200, 20).build());

        addRenderableWidget(new AbstractSliderButton(x - 100, y + 24, 200, 20,
                Component.empty(), (config.renderDistance - 8.0) / 504.0) {
            private int distance() { return 8 + (int)Math.round(value * 504); }
            protected void updateMessage() {
                setMessage(Component.translatable("screen.playercull.render_distance", distance()));
            }
            protected void applyValue() { config.setRenderDistance(distance()); }
        });

        addRenderableWidget(new AbstractSliderButton(x - 100, y + 47, 200, 20,
                Component.empty(), (config.maxVisiblePlayers - 1) / 199.0) {
            private int count() { return 1 + (int)Math.round(value * 199); }
            protected void updateMessage() {
                setMessage(Component.translatable("screen.playercull.max_total", count()));
            }
            protected void applyValue() { config.setMaxVisiblePlayers(count()); }
        });

        addRenderableWidget(Button.builder(Component.literal("−"), b -> {
            config.removeLastPreset();
            selectedPreset = Math.min(selectedPreset, config.presets.size() - 1);
            rebuildWidgets();
        }).bounds(x - 100, y + 72, 28, 20).build());
        addRenderableWidget(Button.builder(Component.literal("+"), b -> {
            config.addPreset();
            selectedPreset = config.presets.size() - 1;
            rebuildWidgets();
        }).bounds(x + 72, y + 72, 28, 20).build());
        addRenderableWidget(Button.builder(Component.literal("‹"), b -> {
            selectedPreset = Math.max(0, selectedPreset - 1);
            rebuildWidgets();
        }).bounds(x - 66, y + 72, 24, 20).build());
        addRenderableWidget(Button.builder(Component.literal("›"), b -> {
            selectedPreset = Math.min(config.presets.size() - 1, selectedPreset + 1);
            rebuildWidgets();
        }).bounds(x + 42, y + 72, 24, 20).build());

        if (!config.presets.isEmpty()) {
            PlayerCullConfig.DistancePreset preset = config.presets.get(selectedPreset);
            addRenderableWidget(new AbstractSliderButton(x - 100, y + 119, 200, 20,
                    Component.empty(), (preset.distance - 8) / 504.0) {
                private int distance() { return 8 + (int)Math.round(value * 504); }
                protected void updateMessage() {
                    setMessage(Component.translatable("screen.playercull.preset_distance", selectedPreset + 1, distance()));
                }
                protected void applyValue() {
                    preset.distance = distance();
                    config.sanitize();
                    PlayerCullConfig.save();
                }
            });
            addRenderableWidget(new AbstractSliderButton(x - 100, y + 119, 200, 20,
                    Component.empty(), preset.maxPlayers / 200.0) {
                private int count() { return (int)Math.round(value * 200); }
                protected void updateMessage() {
                    setMessage(Component.translatable("screen.playercull.preset_count", count()));
                }
                protected void applyValue() {
                    preset.maxPlayers = count();
                    PlayerCullConfig.save();
                }
            });
        }

        playerName = new EditBox(font, x - 100, y + 167, 200, 20,
                Component.translatable("screen.playercull.whitelist_name"));
        playerName.setMaxLength(16);
        addRenderableWidget(playerName);
        addRenderableWidget(Button.builder(Component.translatable("screen.playercull.whitelist_add"), b -> {
            config.addWhitelist(playerName.getValue(), 0);
            selectedWhitelist = Math.max(0, config.whitelist.size() - 1);
            playerName.setValue("");
            rebuildWidgets();
        }).bounds(x - 100, y + 167, 200, 20).build());

        addRenderableWidget(Button.builder(Component.literal("‹"), b -> {
            if (!config.whitelist.isEmpty()) selectedWhitelist = Math.max(0, selectedWhitelist - 1);
            rebuildWidgets();
        }).bounds(x - 100, y + 237, 28, 20).build());
        addRenderableWidget(Button.builder(whitelistLabel(config, selectedWhitelist), b -> {
            if (!config.whitelist.isEmpty()) selectedWhitelist = Math.min(config.whitelist.size() - 1, selectedWhitelist + 1);
            rebuildWidgets();
        }).bounds(x - 68, y + 237, 136, 20).build());
        addRenderableWidget(Button.builder(Component.literal("›"), b -> {
            if (!config.whitelist.isEmpty()) selectedWhitelist = Math.min(config.whitelist.size() - 1, selectedWhitelist + 1);
            rebuildWidgets();
        }).bounds(x + 72, y + 237, 28, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("screen.playercull.whitelist_remove"), b -> {
            if (!config.whitelist.isEmpty()) {
                config.whitelist.remove(selectedWhitelist);
                selectedWhitelist = Math.max(0, Math.min(selectedWhitelist, config.whitelist.size() - 1));
                PlayerCullConfig.save();
                rebuildWidgets();
            }
        }).bounds(x - 100, y + 237, 200, 20).build());

        if (!config.whitelist.isEmpty()) {
            PlayerCullConfig.WhitelistEntry entry = config.whitelist.get(selectedWhitelist);
            addRenderableWidget(new AbstractSliderButton(x - 100, y + 237, 200, 20,
                    Component.empty(), entry.maxDistance / 512.0) {
                private int distance() { return (int)Math.round(value * 512); }
                protected void updateMessage() {
                    setMessage(distance() == 0
                            ? Component.translatable("screen.playercull.whitelist_always")
                            : Component.translatable("screen.playercull.whitelist_distance", distance()));
                }
                protected void applyValue() {
                    entry.maxDistance = distance();
                    PlayerCullConfig.save();
                }
            });
        }

        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
                .bounds(x - 100, y + 262, 200, 20).build());
    }

    private static Component whitelistLabel(PlayerCullConfig config, int selected) {
        if (config.whitelist.isEmpty()) return Component.translatable("screen.playercull.whitelist_empty");
        PlayerCullConfig.WhitelistEntry entry = config.whitelist.get(Math.min(config.whitelist.size() - 1, selected));
        return Component.translatable("screen.playercull.whitelist_selected", entry.name);
    }

    private static Component toggleLabel(boolean enabled) {
        return Component.translatable("screen.playercull.toggle",
                Component.translatable(enabled ? "options.on" : "options.off"));
    }

    @Override
    public void onClose() {
        if (minecraft != null) minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
