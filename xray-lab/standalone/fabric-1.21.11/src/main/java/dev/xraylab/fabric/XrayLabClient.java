package dev.xraylab.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Client bootstrap and persistence smoke test.
 * This class only stores the user's toggle preference; it does not inspect
 * hidden server data or render blocks through walls.
 */
public final class XrayLabClient implements ClientModInitializer {
    private static final String ENABLED_KEY = "enabled";
    private static final Path CONFIG_PATH =
        FabricLoader.getInstance().getConfigDir().resolve("xraylab.properties");

    private static KeyMapping toggleKey;
    private static boolean enabled;

    @Override
    public void onInitializeClient() {
        loadPreference();
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.xraylab.toggle", GLFW.GLFW_KEY_X, KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.consumeClick()) {
                enabled = !enabled;
                savePreference();
                if (client.player != null) {
                    client.player.displayClientMessage(
                        Component.literal("Xray Lab: " + (enabled ? "ON" : "OFF")), true
                    );
                }
            }
        });
    }

    private static void loadPreference() {
        if (!Files.isRegularFile(CONFIG_PATH)) {
            enabled = false;
            return;
        }
        Properties properties = new Properties();
        try (var reader = Files.newBufferedReader(CONFIG_PATH)) {
            properties.load(reader);
            enabled = Boolean.parseBoolean(properties.getProperty(ENABLED_KEY, "false"));
        } catch (IOException exception) {
            enabled = false;
            System.err.println("[Xray Lab] Could not read config: " + exception.getMessage());
        }
    }

    private static void savePreference() {
        Properties properties = new Properties();
        properties.setProperty(ENABLED_KEY, Boolean.toString(enabled));
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (var writer = Files.newBufferedWriter(CONFIG_PATH)) {
                properties.store(writer, "Xray Lab client settings");
            }
        } catch (IOException exception) {
            System.err.println("[Xray Lab] Could not save config: " + exception.getMessage());
        }
    }

    public static boolean isEnabled() {
        return enabled;
    }
}
