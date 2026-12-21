package dev.lumina.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.neoforged.fml.loading.FMLPaths;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Tiny JSON backed configuration. Keeping it hand rolled avoids tying the mod
 * to a specific config API and makes the file easy to edit by hand.
 */
public final class LuminaConfig {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FMLPaths.CONFIGDIR.get().resolve("lumina.json");

    private static Data data = new Data();

    private LuminaConfig() {
    }

    public static Data get() {
        return data;
    }

    public static void load() {
        if (!Files.exists(FILE)) {
            save();
            return;
        }
        try (Reader reader = Files.newBufferedReader(FILE, StandardCharsets.UTF_8)) {
            Data loaded = GSON.fromJson(reader, Data.class);
            if (loaded != null) {
                data = loaded;
            }
        } catch (Exception e) {
            // A broken file should never stop the game from starting.
            System.err.println("[Lumina] Failed to read config, using defaults: " + e.getMessage());
            data = new Data();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE, StandardCharsets.UTF_8)) {
                GSON.toJson(data, writer);
            }
        } catch (IOException e) {
            System.err.println("[Lumina] Failed to save config: " + e.getMessage());
        }
    }

    /** Where the HUD is anchored on screen. */
    public enum Corner {
        TOP_LEFT,
        TOP_RIGHT,
        BOTTOM_LEFT,
        BOTTOM_RIGHT;

        public Corner next() {
            return values()[(ordinal() + 1) % values().length];
        }
    }

    public static final class Data {
        // HUD
        public boolean hudEnabled = true;
        public Corner hudCorner = Corner.TOP_LEFT;
        public boolean hudBackground = true;
        public boolean hudHideWithF3 = true;
        public boolean showCoords = true;
        public boolean showDirection = true;
        public boolean showBiome = true;
        public boolean showDimension = true;
        public boolean showFps = true;
        public boolean showPing = true;
        public boolean showDayCount = false;
        public boolean showLight = true;
        public boolean showSpeed = false;

        // Fullbright
        public boolean fullbright = false;
        public double fullbrightGamma = 12.0D;

        // Zoom
        public double zoomFactor = 4.0D;
        public boolean smoothZoom = true;

        // Movement
        public boolean autoSprint = false;

        // Misc
        public boolean shulkerPreview = true;
        public boolean copyAsTpCommand = false;
        public boolean copyWithDimension = false;
    }
}
