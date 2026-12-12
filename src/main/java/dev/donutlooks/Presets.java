package dev.donutlooks;

/** All the choices in the menu. Add a line here to add your own. */
public final class Presets {
    private Presets() {
    }

    public enum Sky {
        VANILLA("Vanilla", 0, 0),
        SUNSET("Sunset", 0xFF7A45, 0xFFC27A),
        SAKURA("Sakura", 0xF29AC2, 0xFFD6E7),
        GALAXY("Galaxy", 0x1B0F4A, 0x6B3FA0),
        BLOOD("Blood red", 0x6E0B14, 0xB3262E),
        OCEAN("Ocean", 0x0B6FB8, 0x7FE0E8),
        TOXIC("Toxic", 0x2E7D32, 0xB2FF59),
        MIDNIGHT("Midnight", 0x02030A, 0x10162E),
        CUSTOM("Custom", 0, 0);

        public final String label;
        public final int sky;
        public final int fog;

        Sky(String label, int sky, int fog) {
            this.label = label;
            this.sky = sky;
            this.fog = fog;
        }
    }

    public enum Sword {
        VANILLA("Vanilla", null),
        KATANA("Katana", "katana"),
        SABER_BLUE("Lightsaber (blue)", "saber_blue"),
        SABER_GREEN("Lightsaber (green)", "saber_green"),
        SABER_RED("Lightsaber (red)", "saber_red"),
        SABER_PURPLE("Lightsaber (purple)", "saber_purple"),
        GREATSWORD("Greatsword", "greatsword"),
        DAGGER("Dagger", "dagger"),
        SCYTHE("Scythe", "scythe"),
        CUSTOM("Custom (your art)", "custom");

        public final String label;
        public final String id;

        Sword(String label, String id) {
            this.label = label;
            this.id = id;
        }
    }

    public enum Hand {
        NORMAL("Normal", 1.0f, 0.0f, 0.0f),
        SMALL("Small", 0.7f, 0.05f, -0.05f),
        TINY("Tiny", 0.45f, 0.1f, -0.1f),
        BIG("Big", 1.35f, 0.0f, 0.0f),
        LOW("Low", 1.0f, 0.0f, -0.2f),
        CUSTOM("Custom", 1.0f, 0.0f, 0.0f);

        public final String label;
        public final float scale;
        public final float x;
        public final float y;

        Hand(String label, float scale, float x, float y) {
            this.label = label;
            this.scale = scale;
            this.x = x;
            this.y = y;
        }
    }

    /** Falls back to the first choice if the config file has a typo. */
    public static <E extends Enum<E>> E parse(Class<E> type, String name) {
        try {
            return Enum.valueOf(type, name);
        } catch (IllegalArgumentException | NullPointerException e) {
            return type.getEnumConstants()[0];
        }
    }
}
