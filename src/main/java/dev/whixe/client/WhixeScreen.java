package dev.whixe.client;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public final class WhixeScreen extends Screen {
    private int page;

    public WhixeScreen() { super(Component.literal("WHIXE CLIENT")); }

    @Override
    protected void init() { build(); }

    private void build() {
        clearWidgets();
        int center = width / 2;
        int top = Math.max(42, height / 2 - 104);
        addRenderableWidget(Button.builder(Component.literal("VISUALS"), b -> { page = 0; build(); })
                .bounds(center - 154, top, 100, 20).build());
        addRenderableWidget(Button.builder(Component.literal("MUSIC"), b -> { page = 1; build(); })
                .bounds(center - 50, top, 100, 20).build());
        addRenderableWidget(Button.builder(Component.literal("PRESETS"), b -> { page = 2; build(); })
                .bounds(center + 54, top, 100, 20).build());
        int y = top + 34;
        if (page == 0) {
            toggle(center, y, "Client visuals", "enabled"); y += 25;
            toggle(center, y, "Cinematic title", "cinematic"); y += 25;
            toggle(center, y, "Coordinates", "coordinates"); y += 25;
            toggle(center, y, "Keystrokes HUD", "keystrokes"); y += 25;
            toggle(center, y, "FPS counter", "showFps");
        } else if (page == 1) {
            addRenderableWidget(Button.builder(Component.literal("Music panel: " + (WhixeConfig.musicPanel ? "ON" : "OFF")), b -> { WhixeConfig.toggle("musicPanel"); build(); })
                    .bounds(center - 100, y, 200, 20).build()); y += 27;
            addRenderableWidget(Button.builder(Component.literal("Play / pause"), b -> WhixeConfig.toggle("playing"))
                    .bounds(center - 100, y, 200, 20).build()); y += 27;
            addRenderableWidget(Button.builder(Component.literal("Edit track title"), b -> {
                WhixeConfig.track = WhixeConfig.track.equals("Choose a track") ? "Night Drive" : "Choose a track";
                WhixeConfig.artist = "WHIXE playlist"; WhixeConfig.save(); build();
            }).bounds(center - 100, y, 200, 20).build());
        } else {
            addRenderableWidget(Button.builder(Component.literal("Clean: minimal HUD"), b -> {
                WhixeConfig.cinematic = false; WhixeConfig.coordinates = false; WhixeConfig.keystrokes = false; WhixeConfig.save(); build();
            }).bounds(center - 100, y, 20 + 180, 20).build()); y += 27;
            addRenderableWidget(Button.builder(Component.literal("Cinematic: all visuals"), b -> {
                WhixeConfig.cinematic = true; WhixeConfig.coordinates = true; WhixeConfig.keystrokes = true; WhixeConfig.showFps = true; WhixeConfig.save(); build();
            }).bounds(center - 100, y, 200, 20).build()); y += 27;
            addRenderableWidget(Button.builder(Component.literal("Save current config"), b -> WhixeConfig.save())
                    .bounds(center - 100, y, 200, 20).build());
        }
        addRenderableWidget(Button.builder(Component.literal("DONE"), b -> onClose())
                .bounds(center - 40, top + 164, 80, 20).build());
    }

    private void toggle(int center, int y, String label, String key) {
        boolean state = switch (key) {
            case "enabled" -> WhixeConfig.enabled;
            case "cinematic" -> WhixeConfig.cinematic;
            case "coordinates" -> WhixeConfig.coordinates;
            case "keystrokes" -> WhixeConfig.keystrokes;
            default -> WhixeConfig.showFps;
        };
        addRenderableWidget(Button.builder(Component.literal(label + ": " + (state ? "ON" : "OFF")), b -> { WhixeConfig.toggle(key); build(); })
                .bounds(center - 100, y, 200, 20).build());
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
        super.extractBackground(context, mouseX, mouseY, delta);
        int x = width / 2 - 165, y = height / 2 - 125;
        context.fill(x, y, x + 330, y + 210, 0xF014191D);
        context.fill(x, y, x + 330, y + 2, WhixeConfig.accent);
        context.text(font, "WHIXE CLIENT", x + 14, y + 12, 0xFFFFFFFF, false);
        context.text(font, "VISUALS  /  MUSIC  /  PROFILES", x + 14, y + 24, 0xFF9CA9AE, false);
    }

    @Override public boolean isPauseScreen() { return false; }
}
