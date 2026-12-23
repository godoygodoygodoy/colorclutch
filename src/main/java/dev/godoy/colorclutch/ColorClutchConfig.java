package dev.godoy.colorclutch;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.registries.BuiltInRegistries;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public final class ColorClutchConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().setLenient().create();
    private static Path file;
    public static Settings current = Settings.defaults();

    private ColorClutchConfig() {}

    public static void load() {
        // The file is created when a world/server is first available.
        current = Settings.defaults();
    }

    public static void reload(MinecraftServer server) {
        file = server.getServerDirectory().resolve("config").resolve("colorclutch.json");
        try {
            Files.createDirectories(file.getParent());
            if (!Files.exists(file)) {
                try (var example = ColorClutchConfig.class.getResourceAsStream("/colorclutch.example.json")) {
                    if (example != null) Files.copy(example, file);
                    else Files.writeString(file, GSON.toJson(Settings.defaults()));
                }
            }
            Settings loaded = GSON.fromJson(Files.readString(file), Settings.class);
            current = loaded == null ? Settings.defaults() : loaded;
            current.normalize();
            ColorClutch.LOGGER.info("Loaded Color Clutch config from {}", file);
        } catch (IOException | JsonParseException exception) {
            ColorClutch.LOGGER.error("Could not load colorclutch.json; using defaults.", exception);
            current = Settings.defaults();
        }
    }

    public static final class Settings {
        public int intervalSeconds = 60;
        public int countdownSeconds = 10;
        public int restoreDelaySeconds = 6;
        public int radius = 20;
        public boolean particles = true;
        public String rouletteSound = "minecraft:ui_button_click";
        public String alertSound = "minecraft:block.note_block.hat";
        public String clearSound = "minecraft:entity.generic.explode";
        public String restoreSound = "minecraft:entity.experience_orb.pickup";
        public Map<String, ColorRule> colors = new LinkedHashMap<>();

        static Settings defaults() {
            Settings s = new Settings();
            s.colors.put("Verde", new ColorRule(0.18f, 0.85f, 0.28f, List.of(
                    "minecraft:grass_block", "minecraft:oak_leaves", "minecraft:emerald_block",
                    "minecraft:green_wool", "minecraft:green_concrete", "minecraft:moss_block")));
            s.colors.put("Vermelho", new ColorRule(0.95f, 0.12f, 0.16f, List.of(
                    "minecraft:red_wool", "minecraft:red_concrete", "minecraft:redstone_block",
                    "minecraft:red_terracotta", "minecraft:crimson_planks")));
            s.colors.put("Azul", new ColorRule(0.12f, 0.35f, 0.98f, List.of(
                    "minecraft:blue_wool", "minecraft:blue_concrete", "minecraft:lapis_block",
                    "minecraft:blue_ice", "minecraft:prismarine")));
            s.colors.put("Amarelo", new ColorRule(1.0f, 0.82f, 0.12f, List.of(
                    "minecraft:yellow_wool", "minecraft:yellow_concrete", "minecraft:gold_block",
                    "minecraft:hay_block", "minecraft:raw_gold_block")));
            s.normalize();
            return s;
        }

        void normalize() {
            intervalSeconds = Math.max(5, intervalSeconds);
            countdownSeconds = Math.max(3, countdownSeconds);
            restoreDelaySeconds = Math.max(1, restoreDelaySeconds);
            radius = Math.max(1, Math.min(64, radius));
            if (colors == null) colors = new LinkedHashMap<>();
            colors.entrySet().removeIf(e -> e.getKey() == null || e.getValue() == null);
        }

        public boolean accepts(String color, Block block) {
            ColorRule rule = colors.get(color);
            return rule != null && rule.blocks != null
                    && rule.blocks.contains(BuiltInRegistries.BLOCK.getKey(block).toString());
        }

        public List<String> colorNames() {
            return new ArrayList<>(colors.keySet());
        }
    }

    public static final class ColorRule {
        public float red, green, blue;
        public List<String> blocks;
        public ColorRule(float red, float green, float blue, List<String> blocks) {
            this.red = red; this.green = green; this.blue = blue; this.blocks = blocks;
        }
    }
}
