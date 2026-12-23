package dev.godoy.colorclutch;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import net.minecraft.server.MinecraftServer;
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
            current.migrateLegacyDefaults();
            current.normalize();
            ColorClutch.LOGGER.info("Loaded Color Clutch config from {}", file);
        } catch (IOException | JsonParseException exception) {
            ColorClutch.LOGGER.error("Could not load colorclutch.json; using defaults.", exception);
            current = Settings.defaults();
        }
    }

    public static final class Settings {
        public int intervalSeconds = 90;
        public int countdownSeconds = 15;
        public int restoreDelaySeconds = 6;
        public int radius = 20;
        public boolean particles = true;
        public int particleCount = 8;
        public String rouletteSound = "minecraft:ui_button_click";
        public String alertSound = "minecraft:block.note_block.hat";
        public String clearSound = "minecraft:entity.generic.explode";
        public String restoreSound = "minecraft:entity.experience_orb.pickup";
        public Map<String, ColorRule> colors = new LinkedHashMap<>();

        static Settings defaults() {
            Settings s = new Settings();
            s.colors.put("Verde", rule(0.18f, 0.85f, 0.28f,
                    "grass_block", "oak_leaves", "emerald_block", "green_wool", "green_concrete",
                    "green_terracotta", "green_stained_glass", "green_stained_glass_pane", "green_carpet",
                    "moss_block", "moss_carpet", "slime_block", "cactus", "melon", "sea_pickle",
                    "lime_wool", "lime_concrete", "lime_terracotta", "lime_stained_glass"));
            s.colors.put("Vermelho", rule(0.95f, 0.12f, 0.16f,
                    "red_wool", "red_concrete", "redstone_block", "red_terracotta", "crimson_planks",
                    "red_stained_glass", "red_stained_glass_pane", "red_carpet", "redstone_ore",
                    "redstone_lamp", "nether_wart_block", "magma_block", "brick_block",
                    "lava"));
            s.colors.put("Azul", rule(0.12f, 0.35f, 0.98f,
                    "blue_wool", "blue_concrete", "lapis_block", "blue_ice", "prismarine",
                    "blue_terracotta", "blue_stained_glass", "blue_stained_glass_pane", "blue_carpet",
                    "packed_ice", "ice", "warped_planks", "warped_wart_block", "diamond_block",
                    "diamond_ore", "deepslate_diamond_ore", "water"));
            s.colors.put("Amarelo", rule(1.0f, 0.82f, 0.12f,
                    "yellow_wool", "yellow_concrete", "gold_block", "hay_block", "raw_gold_block",
                    "yellow_terracotta", "yellow_stained_glass", "yellow_stained_glass_pane",
                    "yellow_carpet", "sand", "sandstone", "smooth_sandstone", "cut_sandstone",
                    "chiseled_sandstone", "glowstone", "sponge", "wet_sponge", "dried_kelp_block",
                    "lava", "crafting_table"));
            s.colors.put("Branco", rule(0.96f, 0.96f, 0.96f,
                    "white_wool", "white_concrete", "white_terracotta", "white_stained_glass",
                    "white_stained_glass_pane", "white_carpet", "snow_block", "snow", "powder_snow",
                    "quartz_block", "smooth_quartz", "quartz_bricks", "chiseled_quartz_block",
                    "quartz_pillar", "bone_block", "diorite", "calcite", "birch_planks", "birch_log",
                    "birch_wood", "birch_leaves", "sand", "sandstone", "smooth_sandstone"));
            s.colors.put("Ciano", rule(0.0f, 0.82f, 0.88f,
                    "cyan_wool", "cyan_concrete", "cyan_terracotta", "cyan_stained_glass",
                    "cyan_stained_glass_pane", "cyan_carpet", "diamond_block", "diamond_ore",
                    "deepslate_diamond_ore", "prismarine", "prismarine_bricks", "dark_prismarine",
                    "sea_lantern", "conduit", "oxidized_copper", "waxed_oxidized_copper_block",
                    "water"));
            s.colors.put("Rosa", rule(1.0f, 0.48f, 0.68f,
                    "pink_wool", "pink_concrete", "pink_terracotta", "pink_stained_glass",
                    "pink_stained_glass_pane", "pink_carpet", "cherry_planks", "cherry_log",
                    "cherry_wood", "cherry_leaves", "cherry_sapling", "peony", "pink_tulip",
                    "spore_blossom", "brain_coral_block", "brain_coral"));
            s.colors.put("Marrom", rule(0.48f, 0.29f, 0.16f,
                    "brown_wool", "brown_concrete", "brown_terracotta", "brown_stained_glass",
                    "brown_stained_glass_pane", "brown_carpet", "dirt", "coarse_dirt", "rooted_dirt",
                    "mud", "packed_mud", "mud_bricks", "farmland", "dirt_path", "podzol", "mycelium",
                    "oak_planks", "oak_log", "oak_wood", "spruce_planks", "spruce_log", "spruce_wood",
                    "jungle_planks", "jungle_log", "jungle_wood", "dark_oak_planks", "dark_oak_log",
                    "dark_oak_wood", "mangrove_planks", "mangrove_log", "mangrove_wood",
                    "brown_mushroom_block", "note_block", "crafting_table", "barrel", "chest",
                    "trapped_chest", "bookshelf", "lectern", "jukebox", "scaffolding"));
            s.colors.put("Cinza", rule(0.52f, 0.55f, 0.58f,
                    "gray_wool", "gray_concrete", "gray_terracotta", "gray_stained_glass",
                    "gray_stained_glass_pane", "gray_carpet", "light_gray_wool", "light_gray_concrete",
                    "light_gray_terracotta", "light_gray_stained_glass", "light_gray_stained_glass_pane",
                    "light_gray_carpet", "stone", "cobblestone", "stone_bricks", "cracked_stone_bricks",
                    "mossy_stone_bricks", "andesite", "polished_andesite", "deepslate",
                    "cobbled_deepslate", "polished_deepslate", "deepslate_bricks",
                    "deepslate_tiles", "tuff", "polished_tuff", "iron_block", "raw_iron_block",
                    "gravel", "basalt", "polished_basalt", "gray_glazed_terracotta",
                    "diamond_block", "diamond_ore", "deepslate_diamond_ore"));
            s.colors.put("Preto", rule(0.10f, 0.10f, 0.12f,
                    "black_wool", "black_concrete", "black_terracotta", "black_stained_glass",
                    "black_stained_glass_pane", "black_carpet", "obsidian", "crying_obsidian",
                    "coal_block", "coal_ore", "deepslate_coal_ore", "blackstone", "polished_blackstone",
                    "polished_blackstone_bricks", "gilded_blackstone", "wither_rose", "dragon_egg",
                    "netherite_block", "sculk", "sculk_catalyst", "sculk_shrieker", "sculk_sensor",
                    "diamond_block", "diamond_ore", "deepslate_diamond_ore"));
            s.colors.put("Laranja", rule(1.0f, 0.48f, 0.08f,
                    "orange_wool", "orange_concrete", "orange_terracotta", "orange_stained_glass",
                    "orange_stained_glass_pane", "orange_carpet", "pumpkin", "carved_pumpkin",
                    "jack_o_lantern", "copper_block", "exposed_copper", "cut_copper",
                    "orange_tulip", "fire_coral_block", "fire_coral", "crafting_table", "lava"));
            s.colors.put("Roxo", rule(0.58f, 0.20f, 0.88f,
                    "purple_wool", "purple_concrete", "purple_terracotta", "purple_stained_glass",
                    "purple_stained_glass_pane", "purple_carpet", "purpur_block", "purpur_pillar",
                    "amethyst_block", "budding_amethyst", "amethyst_cluster", "chorus_plant",
                    "chorus_flower", "end_rod", "magenta_wool", "magenta_concrete"));
            return s;
        }

        private static ColorRule rule(float r, float g, float b, String... paths) {
            List<String> ids = new ArrayList<>();
            for (String path : paths) ids.add("minecraft:" + path);
            return new ColorRule(r, g, b, ids);
        }

        void migrateLegacyDefaults() {
            // Merge the expanded defaults into older config files without
            // removing custom colors, settings, or existing block assignments.
            Settings defaults = Settings.defaults();
            if (intervalSeconds == 60) intervalSeconds = 90;
            if (countdownSeconds == 10) countdownSeconds = 15;
            if (particleCount <= 0) particleCount = defaults.particleCount;
            if (colors == null) colors = new LinkedHashMap<>();
            for (Map.Entry<String, ColorRule> entry : defaults.colors.entrySet()) {
                ColorRule existing = colors.get(entry.getKey());
                if (existing == null) {
                    colors.put(entry.getKey(), entry.getValue());
                } else {
                    if (existing.blocks == null) existing.blocks = new ArrayList<>();
                    for (String blockId : entry.getValue().blocks) {
                        if (!existing.blocks.contains(blockId)) existing.blocks.add(blockId);
                    }
                }
            }
        }

        void normalize() {
            intervalSeconds = Math.max(5, intervalSeconds);
            countdownSeconds = Math.max(3, countdownSeconds);
            restoreDelaySeconds = Math.max(1, restoreDelaySeconds);
            radius = Math.max(1, Math.min(64, radius));
            particleCount = Math.max(1, Math.min(40, particleCount));
            if (colors == null) colors = new LinkedHashMap<>();
            colors.entrySet().removeIf(e -> e.getKey() == null || e.getValue() == null);
        }

        public boolean accepts(String color, Block block) {
            String blockId = BuiltInRegistries.BLOCK.getKey(block).toString();
            // A block survives if it belongs to the selected color OR to any
            // overlapping color category configured in the JSON.
            ColorRule rule = colors.get(color);
            return rule != null && rule.blocks != null && rule.blocks.contains(blockId);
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
