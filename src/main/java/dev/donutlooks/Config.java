package dev.donutlooks;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import net.fabricmc.loader.api.FabricLoader;

/** Saved to config/donutlooks.json. Edit it by hand or use the in-game menu. */
public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("donutlooks.json");
    private static Config instance;

    public String sky = "VANILLA";
    public String sword = "VANILLA";
    public String hand = "NORMAL";

    // Used when sky = CUSTOM (hex colours)
    public String customSky = "#7B3FE4";
    public String customFog = "#F4A6D7";

    // Used when hand = CUSTOM
    public float scale = 1.0f;
    public float x = 0.0f;
    public float y = 0.0f;

    public boolean ironElytra = true;
    // Price shown on the fake elytra. Change it here, then press "Reload config file".
    public String elytraPrice = "$633M";
    public boolean showFps = false;
    public boolean showCoords = false;

    public String trail = "OFF";
    public String wings = "OFF";
    public String theme = "MIDNIGHT";
    // Where the menu was dragged to, measured from the screen centre
    public int menuX = 0;
    public int menuY = 0;

    public static Config get() {
        if (instance == null) load();
        return instance;
    }

    public static void load() {
        try {
            if (Files.exists(FILE)) instance = GSON.fromJson(Files.readString(FILE), Config.class);
        } catch (IOException | RuntimeException e) {
            System.err.println("[DonutLooks] Could not read config: " + e);
        }
        if (instance == null) instance = new Config();
    }

    public static void save() {
        try {
            Files.writeString(FILE, GSON.toJson(get()));
        } catch (IOException e) {
            System.err.println("[DonutLooks] Could not save config: " + e);
        }
    }
}
