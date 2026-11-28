package dev.venom.client.module;

import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

public final class FeatureRegistry {
    private static final Map<String, Feature> FEATURES = new LinkedHashMap<>();
    private static final Path CONFIG = FabricLoader.getInstance().getConfigDir().resolve("venom-dlc.properties");

    static {
        add(new Feature("watermark", "VENOM watermark", "Compact client label", Feature.Category.HUD, true));
        add(new Feature("coordinates", "Coordinates", "Player position overlay", Feature.Category.HUD, true));
        add(new Feature("fps", "FPS counter", "Current client frame rate", Feature.Category.HUD, true));
        add(new Feature("clock", "Clock", "Local time overlay", Feature.Category.HUD, false));
        add(new Feature("crosshair", "Custom crosshair", "Minimal plus-shaped crosshair", Feature.Category.VISUALS, false));
        add(new Feature("totem-popups", "Totem notifications", "Visual notification placeholder", Feature.Category.VISUALS, false));
        add(new Feature("clean-interface", "Clean interface", "Keeps VENOM panels compact", Feature.Category.INTERFACE, true));
        load();
    }

    private FeatureRegistry() { }
    private static void add(Feature feature) { FEATURES.put(feature.id(), feature); }
    public static Collection<Feature> all() { return FEATURES.values(); }
    public static Feature get(String id) { return FEATURES.get(id); }

    public static void save() {
        Properties properties = new Properties();
        FEATURES.forEach((id, feature) -> properties.setProperty(id, Boolean.toString(feature.enabled())));
        try {
            Files.createDirectories(CONFIG.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG)) { properties.store(writer, "VENOM DLC settings"); }
        } catch (IOException ignored) { }
    }

    private static void load() {
        if (!Files.exists(CONFIG)) return;
        Properties properties = new Properties();
        try (Reader reader = Files.newBufferedReader(CONFIG)) {
            properties.load(reader);
            FEATURES.forEach((id, feature) -> {
                String value = properties.getProperty(id);
                if (value != null) feature.setEnabled(Boolean.parseBoolean(value));
            });
        } catch (IOException ignored) { }
    }
}
