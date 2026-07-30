package ru.codex.inventoryscale;

import net.fabricmc.loader.api.FabricLoader;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

final class Config {
    private static final Path FILE =
            FabricLoader.getInstance().getConfigDir().resolve("inventory-scale.properties");

    private Config() {
    }

    static void load() {
        try {
            Properties properties = new Properties();
            if (Files.exists(FILE)) {
                try (BufferedReader reader = Files.newBufferedReader(FILE)) {
                    properties.load(reader);
                }
            }
            InventoryScaleClient.setScaleWithoutSaving(
                    Float.parseFloat(properties.getProperty("scale", Float.toString(InventoryScaleClient.DEFAULT))));
        } catch (Exception e) {
            InventoryScaleClient.setScaleWithoutSaving(InventoryScaleClient.DEFAULT);
        }
    }

    static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            Properties properties = new Properties();
            properties.setProperty("scale", Float.toString(InventoryScaleClient.getScale()));
            try (BufferedWriter writer = Files.newBufferedWriter(FILE)) {
                properties.store(writer, "Inventory Scale configuration");
            }
        } catch (Exception ignored) {
        }
    }
}
