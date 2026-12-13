package dev.whixe.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

public final class WhixeClient implements ClientModInitializer {
    private static KeyMapping openKey;

    @Override
    public void onInitializeClient() {
        WhixeConfig.load();
        openKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.whixe.open", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_0,
                KeyMapping.Category.MISC));
        WhixeHud.register();
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openKey.consumeClick()) client.setScreen(new WhixeScreen());
            WhixeConfig.tick(client);
        });
    }
}
