package dev.xraylab.fabric;

import dev.xraylab.core.ConfigStore;
import dev.xraylab.core.XrayConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.nio.file.Path;

/**
 * Fabric entrypoint. Settings are backed by the loader-independent core model.
 * The adapter only reads and writes client configuration; it does not request
 * or reconstruct block states that the server has not sent to the client.
 */
public final class XrayLabClient implements ClientModInitializer {
    private static final Path CONFIG_PATH =
        FabricLoader.getInstance().getConfigDir().resolve("xraylab.json");

    private static XrayConfig config;
    private static KeyMapping toggleKey;

    @Override
    public void onInitializeClient() {
        loadConfig();
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.xraylab.toggle", GLFW.GLFW_KEY_X, KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.consumeClick()) {
                config.setEnabled(!config.enabled());
                saveConfig();
                if (client.player != null) {
                    client.player.displayClientMessage(
                        Component.literal("Xray Lab: " + (config.enabled() ? "ON" : "OFF")), true
                    );
                }
            }
        });
    }

    private static void loadConfig() {
        try {
            config = ConfigStore.load(CONFIG_PATH);
        } catch (IOException exception) {
            config = new XrayConfig();
            System.err.println("[Xray Lab] Could not load config; using defaults: "
                + exception.getMessage());
        }
    }

    private static void saveConfig() {
        try {
            ConfigStore.save(CONFIG_PATH, config);
        } catch (IOException exception) {
            System.err.println("[Xray Lab] Could not save config: " + exception.getMessage());
        }
    }

    public static boolean isEnabled() {
        return config != null && config.enabled();
    }

    public static XrayConfig config() {
        return config;
    }
}
