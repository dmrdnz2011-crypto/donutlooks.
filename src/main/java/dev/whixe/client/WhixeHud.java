package dev.whixe.client;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.resources.Identifier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class WhixeHud {
    private WhixeHud() { }

    public static void register() {
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Identifier.fromNamespaceAndPath("whixe", "hud"),
                (context, delta) -> render(Minecraft.getInstance(), context));
    }

    private static void render(Minecraft client, GuiGraphicsExtractor context) {
        if (!WhixeConfig.enabled || client.player == null) return;
        int w = client.getWindow().getGuiScaledWidth();
        int h = client.getWindow().getGuiScaledHeight();
        var font = client.font;
        if (WhixeConfig.coordinates) {
            String pos = String.format("XYZ  %.1f / %.1f / %.1f", client.player.getX(), client.player.getY(), client.player.getZ());
            context.fill(8, h - 24, 132, h - 8, 0xB012171B);
            context.text(font, pos, 13, h - 20, WhixeConfig.accent, false);
        }
        if (WhixeConfig.showFps) {
            context.fill(8, 8, 92, 27, 0xB012171B);
            context.text(font, "FPS  " + client.getFps(), 14, 14, 0xFFFFFFFF, false);
        }
        if (WhixeConfig.keystrokes) drawKeys(client, context, w);
        if (WhixeConfig.musicPanel) drawMusic(context, w, h);
        if (WhixeConfig.cinematic && WhixeConfig.playing) {
            String title = "NOW PLAYING  |  " + WhixeConfig.track + "  -  " + WhixeConfig.artist;
            int tw = font.width(title);
            context.fill(w / 2 - tw / 2 - 12, 12, w / 2 + tw / 2 + 12, 34, 0xC0101519);
            context.fill(w / 2 - tw / 2 - 12, 12, w / 2 + tw / 2 + 12, 13, WhixeConfig.accent);
            context.text(font, title, w / 2 - tw / 2, 20, 0xFFFFFFFF, false);
        }
    }

    private static void drawMusic(GuiGraphicsExtractor context, int w, int h) {
        int x = w - 150, y = h - 54;
        context.fill(x, y, w - 8, h - 8, 0xD012171B);
        context.fill(x, y, x + 2, h - 8, WhixeConfig.accent);
        context.text(Minecraft.getInstance().font, WhixeConfig.playing ? "PLAYING  " + WhixeConfig.elapsed() : "PAUSED", x + 10, y + 8, WhixeConfig.accent, false);
        context.text(Minecraft.getInstance().font, WhixeConfig.track, x + 10, y + 22, 0xFFFFFFFF, false);
        context.text(Minecraft.getInstance().font, WhixeConfig.artist, x + 10, y + 35, 0xFF9CA9AE, false);
    }

    private static void drawKeys(Minecraft client, GuiGraphicsExtractor context, int w) {
        int x = w - 98, y = 42;
        var o = client.options;
        var keys = new net.minecraft.client.KeyMapping[] {o.keyUp, o.keyLeft, o.keyDown, o.keyRight};
        int[][] at = {{1, 0}, {0, 1}, {1, 1}, {2, 1}};
        context.fill(x, y, x + 88, y + 62, 0xA012171B);
        for (int i = 0; i < keys.length; i++) {
            int kx = x + 4 + at[i][0] * 27, ky = y + 4 + at[i][1] * 27;
            context.fill(kx, ky, kx + 24, ky + 23, keys[i].isDown() ? WhixeConfig.accent : 0xFF293339);
            context.centeredText(client.font, keys[i].getTranslatedKeyMessage().getString(), kx + 12, ky + 8, 0xFFFFFFFF);
        }
    }
}
