package dev.donutlooks;

import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;

public class DonutLooks implements ClientModInitializer {
    public static final String ID = "donutlooks";

    @Override
    public void onInitializeClient() {
        Config.load();

        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(ID, "main"));
        KeyMapping menuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.donutlooks.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, category));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.consumeClick()) {
                if (client.screen == null) client.setScreen(new MenuScreen());
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(Effects::tick);

        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Identifier.fromNamespaceAndPath(ID, "info"),
                (graphics, delta) -> {
                    Minecraft client = Minecraft.getInstance();
                    if (client.player == null) return;
                    int line = 4;
                    if (Config.get().showFps) {
                        graphics.text(client.font, "FPS: " + client.getFps(), 4, line, 0xFFFFFFFF);
                        line += 10;
                    }
                    if (Config.get().showCoords) {
                        BlockPos pos = client.player.blockPosition();
                        graphics.text(client.font, "XYZ: " + pos.getX() + " " + pos.getY() + " " + pos.getZ(), 4, line, 0xFFFFFFFF);
                    }
                });
    }
}
