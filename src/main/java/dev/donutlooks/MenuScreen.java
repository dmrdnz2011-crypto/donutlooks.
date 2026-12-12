package dev.donutlooks;

import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Supplier;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class MenuScreen extends Screen {
    public MenuScreen() {
        super(Component.literal("Donut Looks"));
    }

    @Override
    protected void init() {
        Config c = Config.get();
        int left = width / 2 - 155;
        int right = width / 2 + 5;
        int top = Math.max(8, height / 2 - 100);

        addRenderableWidget(new StringWidget(width / 2 - 100, top, 200, 20, title, font));

        cycle(left, top + 26, "Sky", Presets.Sky.class, () -> c.sky, v -> c.sky = v, e -> e.label);
        cycle(right, top + 26, "Sword", Presets.Sword.class, () -> c.sword, v -> c.sword = v, e -> e.label);
        cycle(left, top + 50, "Hand", Presets.Hand.class, () -> c.hand, v -> c.hand = v, e -> e.label);

        toggle(right, top + 50, "FPS", () -> c.showFps, v -> c.showFps = v);
        toggle(left, top + 74, "Coords", () -> c.showCoords, v -> c.showCoords = v);

        toggle(left, top + 122, "Iron chest = Elytra", () -> c.ironElytra, v -> c.ironElytra = v);

        // These three only apply when Hand = Custom
        addRenderableWidget(new Slider(right, top + 74, "Size", 0.3f, 2.0f, c.scale, v -> c.scale = v));
        addRenderableWidget(new Slider(left, top + 98, "Left / right", -0.6f, 0.6f, c.x, v -> c.x = v));
        addRenderableWidget(new Slider(right, top + 98, "Down / up", -0.6f, 0.6f, c.y, v -> c.y = v));

        addRenderableWidget(Button.builder(Component.literal("Reload config file"), b -> {
            Config.load();
            rebuildWidgets();
        }).bounds(left, top + 150, 150, 20).build());
        addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
                .bounds(right, top + 150, 150, 20).build());
    }

    private <E extends Enum<E>> void cycle(int x, int y, String name, Class<E> type, Supplier<String> get,
            Consumer<String> set, java.util.function.Function<E, String> label) {
        Supplier<Component> text = () -> Component.literal(name + ": " + label.apply(Presets.parse(type, get.get())));
        addRenderableWidget(Button.builder(text.get(), button -> {
            E[] all = type.getEnumConstants();
            E next = all[(Presets.parse(type, get.get()).ordinal() + 1) % all.length];
            set.accept(next.name());
            button.setMessage(text.get());
        }).bounds(x, y, 150, 20).build());
    }

    private void toggle(int x, int y, String name, Supplier<Boolean> get, Consumer<Boolean> set) {
        Supplier<Component> text = () -> Component.literal(name + ": " + (get.get() ? "ON" : "OFF"));
        addRenderableWidget(Button.builder(text.get(), button -> {
            set.accept(!get.get());
            button.setMessage(text.get());
        }).bounds(x, y, 150, 20).build());
    }

    @Override
    public void onClose() {
        Config.save();
        super.onClose();
    }

    private static final class Slider extends AbstractSliderButton {
        private final String name;
        private final float min;
        private final float max;
        private final Consumer<Float> set;

        Slider(int x, int y, String name, float min, float max, float current, Consumer<Float> set) {
            super(x, y, 150, 20, Component.empty(), Math.clamp((current - min) / (max - min), 0.0f, 1.0f));
            this.name = name;
            this.min = min;
            this.max = max;
            this.set = set;
            updateMessage();
        }

        private float actual() {
            return min + (float) value * (max - min);
        }

        @Override
        protected void updateMessage() {
            setMessage(Component.literal(name + ": " + String.format(Locale.ROOT, "%.2f", actual())));
        }

        @Override
        protected void applyValue() {
            set.accept(actual());
        }
    }
}
