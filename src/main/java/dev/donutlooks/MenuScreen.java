package dev.donutlooks;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.Supplier;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Search bar on top, categories on the left, setting cards on the right. */
public class MenuScreen extends Screen {
    private static final String[] CATEGORIES = {"All", "Sky", "Sword", "Hand", "Effects", "HUD", "Extra"};
    private enum Theme {
        MIDNIGHT("Midnight", 0xD0141B2A, 0x90303B55, 0xC0435075, 0xFFFF7AC6),
        FOREST("Forest", 0xD0122418, 0x902C4A36, 0xC03F6B4C, 0xFF6EE79A),
        CRIMSON("Crimson", 0xD0261014, 0x9052262E, 0xC0753540, 0xFFFF6B6B),
        AMETHYST("Amethyst", 0xD01D1430, 0x9040305E, 0xC05A4485, 0xFFB98CFF);

        final String label;
        final int panel, card, hover, accent;

        Theme(String label, int panel, int card, int hover, int accent) {
            this.label = label;
            this.panel = panel;
            this.card = card;
            this.hover = hover;
            this.accent = accent;
        }
    }

    private static Theme theme() {
        return Presets.parse(Theme.class, Config.get().theme);
    }

    private static final int TEXT = 0xFFFFFFFF;
    private static final int DIM = 0xFFAAB4CC;
    private static final int CARD_H = 34;

    /** step: +1 or -1. toggle is null unless the card is a switch. */
    private record Card(String category, String name, Supplier<String> value, IntConsumer step,
            Supplier<Boolean> toggle) {
    }

    private final List<Card> cards = new ArrayList<>();
    private String category = "All";
    private String query = "";
    private int scroll;
    private int left;
    private int top;
    private int w;
    private int h;
    private EditBox search;
    private boolean dragging;
    private double grabX;
    private double grabY;

    public MenuScreen() {
        super(Component.literal("Donut Looks"));
    }

    @Override
    protected void init() {
        w = Math.min(width - 16, 420);
        h = Math.min(height - 16, 240);
        place((width - w) / 2 + Config.get().menuX, (height - h) / 2 + Config.get().menuY);

        search = new EditBox(font, left + 10, top + 8, w - 80, 12, Component.literal("Search"));
        search.setBordered(false);
        search.setMaxLength(30);
        search.setHint(Component.literal("Search Donut Looks..."));
        search.setValue(query);
        search.setResponder(v -> {
            query = v;
            scroll = 0;
        });
        addRenderableWidget(search);
        buildCards();
    }

    private void place(int x, int y) {
        left = Math.clamp(x, 0, Math.max(0, width - w));
        top = Math.clamp(y, 0, Math.max(0, height - h));
    }

    private void buildCards() {
        Config c = Config.get();
        cards.clear();
        choice("Sky", "Sky", Presets.Sky.class, () -> c.sky, v -> c.sky = v, e -> e.label);
        choice("Sword", "Sword", Presets.Sword.class, () -> c.sword, v -> c.sword = v, e -> e.label);
        choice("Hand", "Hand style", Presets.Hand.class, () -> c.hand, v -> c.hand = v, e -> e.label);
        number("Size (Custom hand)", 0.3f, 2.0f, () -> c.scale, v -> c.scale = v);
        number("Left / right (Custom)", -0.6f, 0.6f, () -> c.x, v -> c.x = v);
        number("Down / up (Custom)", -0.6f, 0.6f, () -> c.y, v -> c.y = v);
        choice("Effects", "Trail", Effects.Look.class, () -> c.trail, v -> c.trail = v, e -> e.label);
        choice("Effects", "Wings (F5 to see)", Effects.Look.class, () -> c.wings, v -> c.wings = v, e -> e.label);
        choice("Extra", "Menu theme", Theme.class, () -> c.theme, v -> c.theme = v, e -> e.label);
        toggle("HUD", "FPS", () -> c.showFps, v -> c.showFps = v);
        toggle("HUD", "Coords", () -> c.showCoords, v -> c.showCoords = v);
        toggle("Extra", "Iron chest = Elytra", () -> c.ironElytra, v -> c.ironElytra = v);
        cards.add(new Card("Extra", "Reload config file", () -> "Click to reload", d -> {
            Config.load();
            buildCards();
        }, null));
    }

    private <E extends Enum<E>> void choice(String cat, String name, Class<E> type, Supplier<String> get,
            Consumer<String> set, java.util.function.Function<E, String> label) {
        cards.add(new Card(cat, name, () -> label.apply(Presets.parse(type, get.get())), d -> {
            E[] all = type.getEnumConstants();
            set.accept(all[Math.floorMod(Presets.parse(type, get.get()).ordinal() + d, all.length)].name());
        }, null));
    }

    private void number(String name, float min, float max, Supplier<Float> get, Consumer<Float> set) {
        cards.add(new Card("Hand", name, () -> String.format(Locale.ROOT, "%.2f", get.get()),
                d -> set.accept(Math.clamp(get.get() + d * 0.05f, min, max)), null));
    }

    private void toggle(String cat, String name, Supplier<Boolean> get, Consumer<Boolean> set) {
        cards.add(new Card(cat, name, () -> get.get() ? "On" : "Off", d -> set.accept(!get.get()), get));
    }

    /** Searching looks through every category. */
    private List<Card> visible() {
        String q = query.trim().toLowerCase(Locale.ROOT);
        return cards.stream()
                .filter(card -> q.isEmpty()
                        ? category.equals("All") || card.category().equals(category)
                        : (card.name() + " " + card.category()).toLowerCase(Locale.ROOT).contains(q))
                .toList();
    }

    private int rows() {
        return Math.max(1, (h - 38) / (CARD_H + 4));
    }

    private int cardW() {
        return (w - 96 - 12) / 2;
    }

    private static void rounded(GuiGraphicsExtractor g, int x, int y, int w, int h, int color) {
        g.fill(x + 3, y, x + w - 3, y + 1, color);
        g.fill(x + 1, y + 1, x + w - 1, y + 3, color);
        g.fill(x, y + 3, x + w, y + h - 3, color);
        g.fill(x + 1, y + h - 3, x + w - 1, y + h - 1, color);
        g.fill(x + 3, y + h - 1, x + w - 3, y + h, color);
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float delta) {
        super.extractBackground(g, mouseX, mouseY, delta);
        Theme t = theme();
        int PANEL = t.panel;
        int CARD = t.card;
        int HOVER = t.hover;
        int ACCENT = t.accent;
        rounded(g, left, top, w, 26, PANEL);
        g.text(font, ":: drag", left + w - 48, top + 9, DIM);
        rounded(g, left, top + 30, 90, h - 30, PANEL);
        rounded(g, left + 96, top + 30, w - 96, h - 30, PANEL);

        for (int i = 0; i < CATEGORIES.length; i++) {
            int y = top + 36 + i * 20;
            boolean selected = CATEGORIES[i].equals(category) && query.isBlank();
            if (selected || inside(mouseX, mouseY, left + 4, y, 82, 18)) {
                rounded(g, left + 4, y, 82, 18, selected ? HOVER : CARD);
            }
            if (selected) g.fill(left + 7, y + 4, left + 9, y + 14, ACCENT);
            g.text(font, CATEGORIES[i], left + 14, y + 5, selected ? TEXT : DIM);
        }

        List<Card> list = visible();
        int cw = cardW();
        for (int i = scroll * 2; i < Math.min(list.size(), (scroll + rows()) * 2); i++) {
            Card card = list.get(i);
            int x = left + 100 + (i % 2) * (cw + 4);
            int y = top + 34 + (i / 2 - scroll) * (CARD_H + 4);
            rounded(g, x, y, cw, CARD_H, inside(mouseX, mouseY, x, y, cw, CARD_H) ? HOVER : CARD);
            g.text(font, font.plainSubstrByWidth(card.name(), cw - 34), x + 7, y + 7, TEXT);
            g.text(font, font.plainSubstrByWidth(card.value().get(), cw - 34), x + 7, y + 20, DIM);
            if (card.toggle() == null) {
                g.text(font, ">", x + cw - 14, y + 13, DIM);
            } else {
                boolean on = card.toggle().get();
                rounded(g, x + cw - 26, y + 11, 20, 12, on ? ACCENT : 0xFF555F75);
                rounded(g, x + cw - (on ? 16 : 24), y + 13, 8, 8, TEXT);
            }
        }
        if (list.isEmpty()) g.text(font, "Nothing found", left + 106, top + 42, DIM);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x();
        double my = event.y();
        if (event.button() == 0 && inside(mx, my, left + w - 60, top, 60, 26)) {
            dragging = true;
            grabX = mx - left;
            grabY = my - top;
            return true;
        }
        for (int i = 0; i < CATEGORIES.length; i++) {
            if (inside(mx, my, left + 4, top + 36 + i * 20, 82, 18)) {
                category = CATEGORIES[i];
                scroll = 0;
                rebuildClearingSearch();
                return true;
            }
        }
        List<Card> list = visible();
        int cw = cardW();
        for (int i = scroll * 2; i < Math.min(list.size(), (scroll + rows()) * 2); i++) {
            int x = left + 100 + (i % 2) * (cw + 4);
            int y = top + 34 + (i / 2 - scroll) * (CARD_H + 4);
            if (inside(mx, my, x, y, cw, CARD_H)) {
                // Left click goes forward, right click goes back.
                list.get(i).step().accept(event.button() == 1 ? -1 : 1);
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dx, double dy) {
        if (!dragging) return super.mouseDragged(event, dx, dy);
        place((int) (event.x() - grabX), (int) (event.y() - grabY));
        Config.get().menuX = left - (width - w) / 2;
        Config.get().menuY = top - (height - h) / 2;
        search.setPosition(left + 10, top + 8);
        return true;
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        dragging = false;
        return super.mouseReleased(event);
    }

    private void rebuildClearingSearch() {
        query = "";
        rebuildWidgets();
    }

    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        int max = Math.max(0, (visible().size() + 1) / 2 - rows());
        scroll = Math.clamp(scroll - (int) Math.signum(scrollY), 0, max);
        return true;
    }

    @Override
    public void onClose() {
        Config.save();
        super.onClose();
    }
}
