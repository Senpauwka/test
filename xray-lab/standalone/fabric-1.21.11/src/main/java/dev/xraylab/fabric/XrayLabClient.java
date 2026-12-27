package dev.xraylab.fabric;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

/** First client adapter milestone. It does not retrieve server-hidden block states. */
public final class XrayLabClient implements ClientModInitializer {
    private static KeyMapping toggleKey;
    private static boolean enabled;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
            "key.xraylab.toggle", GLFW.GLFW_KEY_X, KeyMapping.Category.MISC
        ));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggleKey.consumeClick()) {
                enabled = !enabled;
                if (client.player != null) {
                    client.player.displayClientMessage(
                        Component.literal("Xray Lab: " + (enabled ? "ON" : "OFF")), true
                    );
                }
            }
        });
    }

    public static boolean isEnabled() { return enabled; }
}
