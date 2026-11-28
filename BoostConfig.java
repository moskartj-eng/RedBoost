package com.redboost;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/** Einstellungen des Boost-Profils (config/redboost.json). */
public class BoostConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("redboost.json");

    public boolean enabled = true;          // Boost beim Welt-Beitritt automatisch anwenden
    public boolean showFps = true;          // FPS-Anzeige (Actionbar)
    public int viewDistance = 6;            // Sichtweite in Chunks
    public int simulationDistance = 5;      // Simulationsdistanz in Chunks
    public double entityDistance = 0.5;     // Entity-Renderdistanz (0.5 - 5.0)
    public int maxFps = 260;                // 260 = unbegrenzt
    public boolean vsync = false;
    public boolean clouds = false;
    public boolean entityShadows = false;
    public boolean fastGraphics = true;     // "Schnell" statt "Schick"
    public boolean minimalParticles = true;
    public int biomeBlend = 0;              // 0 = aus

    public static BoostConfig load() {
        try {
            if (Files.exists(FILE)) {
                BoostConfig c = GSON.fromJson(Files.readString(FILE), BoostConfig.class);
                if (c != null) return c;
            }
        } catch (Exception e) {
            RedBoostClient.LOGGER.warn("Konnte Config nicht lesen, nutze Standardwerte", e);
        }
        BoostConfig c = new BoostConfig();
        c.save();
        return c;
    }

    public void save() {
        try {
            Files.writeString(FILE, GSON.toJson(this));
        } catch (IOException e) {
            RedBoostClient.LOGGER.warn("Konnte Config nicht speichern", e);
        }
    }
}
