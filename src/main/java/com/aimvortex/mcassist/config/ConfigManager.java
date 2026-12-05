package com.aimvortex.mcassist.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("mcassist.json");
    private static McAIConfig config = new McAIConfig();

    private ConfigManager() {
    }

    public static synchronized void load() {
        try {
            if (Files.exists(CONFIG_PATH)) {
                McAIConfig loaded = GSON.fromJson(Files.readString(CONFIG_PATH, StandardCharsets.UTF_8), McAIConfig.class);
                if (loaded != null) {
                    config = loaded;
                    for (ProviderType type : ProviderType.values()) {
                        config.settingsFor(type);
                    }
                    config.selectedType();
                }
            } else {
                save();
            }
        } catch (Exception exception) {
            System.err.println("[McAIssist] Could not load config: " + exception.getMessage());
            config = new McAIConfig();
        }
    }

    public static synchronized McAIConfig get() {
        return config;
    }

    public static synchronized void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            Files.writeString(CONFIG_PATH, GSON.toJson(config), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            System.err.println("[McAIssist] Could not save config: " + exception.getMessage());
        }
    }
}
