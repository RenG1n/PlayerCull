package dev.rengin.playercull;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class PlayerCullConfigScreen extends Screen {
    private final Screen parent;
    private double selectedDistance;

    public PlayerCullConfigScreen(Screen parent) {
        super(Component.translatable("screen.playercull.title"));
        this.parent = parent;
        this.selectedDistance = PlayerCullConfig.get().renderDistance;
    }

    @Override
    protected void init() {
        int centerX = this.width / 2;
        int centerY = this.height / 2;
        PlayerCullConfig config = PlayerCullConfig.get();

        addRenderableWidget(Button.builder(toggleLabel(config.enabled), button -> {
            config.setEnabled(!config.enabled);
            button.setMessage(toggleLabel(config.enabled));
        }).bounds(centerX - 100, centerY - 42, 200, 20).build());

        addRenderableWidget(new AbstractSliderButton(centerX - 100, centerY - 10, 200, 20,
                Component.empty(), (selectedDistance - 8.0) / 504.0) {
            @Override
            protected void updateMessage() {
                setMessage(Component.translatable("screen.playercull.distance", Math.round(selectedDistance)));
            }

            @Override
            protected void applyValue() {
                // Use whole blocks so the displayed value always matches the saved value.
                selectedDistance = Math.round(8.0 + value * 504.0);
            }
        });

        addRenderableWidget(Button.builder(Component.translatable("gui.done"), button -> {
            config.setRenderDistance(selectedDistance);
            onClose();
        }).bounds(centerX - 100, centerY + 25, 200, 20).build());
    }

    private static Component toggleLabel(boolean enabled) {
        return Component.translatable("screen.playercull.toggle", Component.translatable(
                enabled ? "options.on" : "options.off"));
    }

    @Override
    public void onClose() {
        if (minecraft != null) minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
