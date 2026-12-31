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
    private boolean addingFriend;
    private int whitelistScroll;
    private EditBox playerName;

    public PlayerCullConfigScreen(Screen parent) {
        super(Component.translatable("screen.playercull.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        PlayerCullConfig config = PlayerCullConfig.get();
        int x = width / 2;
        int y = Math.max(8, Math.min(height / 2 - 165, height - 355));
        selectedPreset = Math.max(0, Math.min(selectedPreset, config.presets.size() - 1));

        addRenderableWidget(Button.builder(Component.translatable("screen.playercull.github"), b ->
                Util.getPlatform().openUri("https://github.com/RenG1n/PlayerCull"))
                .bounds(width - 112, 8, 104, 20).build());

        addRenderableWidget(Button.builder(toggleLabel(config.enabled), b -> {
            config.setEnabled(!config.enabled);
            b.setMessage(toggleLabel(config.enabled));
        }).bounds(x - 150, y, 300, 20).build());

        addRenderableWidget(new AbstractSliderButton(x - 150, y + 25, 300, 20,
                Component.empty(), (config.renderDistance - 8.0) / 504.0) {
            private int distance() { return 8 + (int)Math.round(value * 504); }
            protected void updateMessage() {
                setMessage(Component.translatable("screen.playercull.distance", distance()));
            }
            protected void applyValue() { config.setRenderDistance(distance()); }
            { updateMessage(); }
        });

        addRenderableWidget(new AbstractSliderButton(x - 150, y + 50, 300, 20,
                Component.empty(), (config.maxVisiblePlayers - 1) / 199.0) {
            private int count() { return 1 + (int)Math.round(value * 199); }
            protected void updateMessage() {
                setMessage(Component.translatable("screen.playercull.max_total", count()));
            }
            protected void applyValue() { config.setMaxVisiblePlayers(count()); }
            { updateMessage(); }
        });

        addRenderableWidget(Button.builder(presetModeLabel(config.presetsEnabled), b -> {
            config.presetsEnabled = !config.presetsEnabled;
            PlayerCullConfig.save();
            rebuildWidgets();
        }).bounds(x - 150, y + 76, 300, 20).build());

        addRenderableWidget(Button.builder(Component.literal("−"), b -> {
            config.removePreset(selectedPreset);
            selectedPreset = Math.max(0, Math.min(selectedPreset, config.presets.size() - 1));
            rebuildWidgets();
        }).bounds(x - 150, y + 102, 32, 20).build());
        Button presetSelector = Button.builder(presetLabel(config, selectedPreset), b -> {
            if (!config.presets.isEmpty()) selectedPreset = (selectedPreset + 1) % config.presets.size();
            rebuildWidgets();
        }).bounds(x - 112, y + 102, 224, 20).build();
        addRenderableWidget(presetSelector);
        addRenderableWidget(Button.builder(Component.literal("+"), b -> {
            int before = config.presets.size();
            config.addPreset();
            if (config.presets.size() > before) selectedPreset = config.presets.size() - 1;
            rebuildWidgets();
        }).bounds(x + 118, y + 102, 32, 20).build());

        if (!config.presets.isEmpty()) {
            PlayerCullConfig.DistancePreset preset = config.presets.get(selectedPreset);
            addRenderableWidget(new AbstractSliderButton(x - 150, y + 128, 300, 20,
                    Component.empty(), (preset.distance - 8) / 504.0) {
                private int distance() { return 8 + (int)Math.round(value * 504); }
                protected void updateMessage() {
                    setMessage(Component.translatable("screen.playercull.preset_distance", selectedPreset + 1, distance()));
                }
                protected void applyValue() {
                    preset.distance = distance();
                    presetSelector.setMessage(presetLabel(config, selectedPreset));
                    PlayerCullConfig.save();
                }
                { updateMessage(); }
            });
            addRenderableWidget(new AbstractSliderButton(x - 150, y + 153, 300, 20,
                    Component.empty(), (preset.maxPlayers - 1) / 199.0) {
                private int count() { return 1 + (int)Math.round(value * 199); }
                protected void updateMessage() {
                    setMessage(Component.translatable("screen.playercull.preset_count", selectedPreset + 1, count()));
                }
                protected void applyValue() {
                    preset.maxPlayers = count();
                    presetSelector.setMessage(presetLabel(config, selectedPreset));
                    PlayerCullConfig.save();
                }
                { updateMessage(); }
            });
        }

        if (addingFriend) {
            playerName = new EditBox(font, x - 150, y + 198, 262, 20,
                    Component.translatable("screen.playercull.whitelist_name"));
            playerName.setMaxLength(16);
            addRenderableWidget(playerName);
            addRenderableWidget(Button.builder(Component.literal("+"), b -> {
                config.addWhitelist(playerName.getValue());
                addingFriend = false;
                rebuildWidgets();
            }).bounds(x + 118, y + 198, 32, 20).build());
        } else {
            addRenderableWidget(Button.builder(Component.translatable("screen.playercull.whitelist_add"), b -> {
                addingFriend = true;
                rebuildWidgets();
            }).bounds(x - 150, y + 198, 300, 20).build());
        }

        int rowY = y + (addingFriend ? 248 : 223);
        int visibleRows = Math.max(0, (height - rowY - 38) / 22);
        int maxScroll = Math.max(0, config.whitelist.size() - visibleRows);
        whitelistScroll = Math.max(0, Math.min(whitelistScroll, maxScroll));
        for (int i = 0; i < Math.min(visibleRows, config.whitelist.size()); i++) {
            final int index = whitelistScroll + i;
            addRenderableWidget(Button.builder(Component.literal("−"), b -> {
                config.whitelist.remove(index);
                whitelistScroll = Math.min(whitelistScroll, Math.max(0, config.whitelist.size() - visibleRows));
                PlayerCullConfig.save();
                rebuildWidgets();
            }).bounds(x + 118, rowY + i * 22, 32, 20).build());
        }

        addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose())
                .bounds(x - 150, height - 28, 300, 20).build());
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        PlayerCullConfig config = PlayerCullConfig.get();
        int y = Math.max(8, Math.min(height / 2 - 165, height - 355));
        int rowY = y + (addingFriend ? 248 : 223);
        if (mouseX >= width / 2 - 155 && mouseX <= width / 2 + 155
                && mouseY >= rowY - 2 && mouseY < height - 32 && !config.whitelist.isEmpty()) {
            int visibleRows = Math.max(0, (height - rowY - 38) / 22);
            int maxScroll = Math.max(0, config.whitelist.size() - visibleRows);
            int next = Math.max(0, Math.min(maxScroll, whitelistScroll - (int)Math.signum(verticalAmount)));
            if (next != whitelistScroll) {
                whitelistScroll = next;
                rebuildWidgets();
                return true;
            }
        }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    @Override
    public void render(net.minecraft.client.gui.GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        super.render(graphics, mouseX, mouseY, delta);
        int y = Math.max(8, Math.min(height / 2 - 165, height - 355));
        graphics.drawCenteredString(font, Component.translatable("screen.playercull.whitelist_title"), width / 2, y + 183, 0xFFFFFF);
        int rowY = y + (addingFriend ? 248 : 223);
        PlayerCullConfig config = PlayerCullConfig.get();
        int visibleRows = Math.max(0, (height - rowY - 38) / 22);
        for (int i = 0; i < Math.min(visibleRows, config.whitelist.size() - whitelistScroll); i++) {
            String name = config.whitelist.get(whitelistScroll + i).name;
            graphics.drawString(font, name, width / 2 - 145, rowY + i * 22 + 6, 0xFFFFFF);
        }
    }

    private static Component presetLabel(PlayerCullConfig config, int selected) {
        if (config.presets.isEmpty()) return Component.translatable("screen.playercull.presets_empty");
        PlayerCullConfig.DistancePreset preset = config.presets.get(selected);
        return Component.translatable("screen.playercull.preset_selected",
                selected + 1, preset.distance, preset.maxPlayers);
    }

    private static Component presetModeLabel(boolean enabled) {
        return Component.translatable("screen.playercull.presets_mode",
                Component.translatable(enabled ? "options.on" : "options.off"));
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