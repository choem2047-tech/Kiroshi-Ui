package com.minhyuk.kiroshihud.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class KiroshiConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("kiroshihud.json");

    private static KiroshiConfig instance = new KiroshiConfig();

    public boolean enabled = true;
    public boolean showVitals = true;
    public boolean showCompass = true;
    public boolean showTelemetry = true;
    public boolean showWeaponHud = true;
    public boolean showHotbar = true;
    public boolean showReticle = true;
    public boolean enableHudSway = true;
    public boolean enableLowHpGlitch = true;
    public boolean enableScanlines = true;

    public float hudScale = 1.0f;
    public float swayIntensity = 1.0f;

    public static KiroshiConfig get() {
        return instance;
    }

    public static void load() {
        if (Files.exists(CONFIG_PATH)) {
            try {
                String json = Files.readString(CONFIG_PATH);
                KiroshiConfig loaded = GSON.fromJson(json, KiroshiConfig.class);
                if (loaded != null) {
                    instance = loaded;
                }
            } catch (IOException ignored) {
            }
        } else {
            save();
        }
    }

    public static void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(instance));
        } catch (IOException ignored) {
        }
    }
}
