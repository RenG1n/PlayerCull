package dev.rengin.playercull;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class PlayerCullClient implements ClientModInitializer {
    private static KeyMapping toggleKey;
    private static KeyMapping settingsKey;

    @Override
    public void onInitializeClient() {
        PlayerCullConfig.load();
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath(PlayerCull.MOD_ID, "controls"));
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.playercull.toggle", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F8, category));
        settingsKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.playercull.settings", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_F7, category));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.consumeClick()) {
                PlayerCullConfig config = PlayerCullConfig.get();
                config.setEnabled(!config.enabled);
                if (client.player != null) {
                    client.player.displayClientMessage(Component.translatable(config.enabled
                            ? "message.playercull.enabled" : "message.playercull.disabled"), true);
                }
            }
            while (settingsKey.consumeClick()) {
                client.setScreen(new PlayerCullConfigScreen(client.screen));
            }
        });
        PlayerCull.LOGGER.info("PlayerCull initialized. Render distance: {} blocks.",
                PlayerCullConfig.get().renderDistance);
    }
}
