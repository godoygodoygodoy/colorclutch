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

            // Cores adicionais: tons claros/escuros e cores intermediárias.
            s.colors.put("Bege", rule(0.82f, 0.73f, 0.52f,
                    "sand", "sandstone", "smooth_sandstone", "cut_sandstone", "chiseled_sandstone",
                    "birch_planks", "birch_log", "birch_wood", "stripped_birch_log", "stripped_birch_wood",
                    "bone_block", "end_stone", "end_stone_bricks", "dried_kelp_block", "scaffolding",
                    "dead_tube_coral_block", "dead_brain_coral_block", "dead_bubble_coral_block",
                    "dead_fire_coral_block", "dead_horn_coral_block", "ochre_froglight"));
            s.colors.put("Azul Bebê", rule(0.42f, 0.72f, 0.98f,
                    "light_blue_wool", "light_blue_concrete", "light_blue_terracotta",
                    "light_blue_stained_glass", "light_blue_stained_glass_pane", "light_blue_carpet",
                    "ice", "packed_ice", "blue_ice", "tube_coral_block", "tube_coral",
                    "soul_fire", "soul_torch", "soul_lantern"));
            s.colors.put("Azul Escuro", rule(0.06f, 0.12f, 0.42f,
                    "blue_wool", "blue_concrete", "blue_terracotta", "blue_stained_glass",
                    "blue_stained_glass_pane", "blue_carpet", "lapis_block", "lapis_ore",
                    "deepslate_lapis_ore", "prismarine", "warped_wart_block", "warped_stem",
                    "stripped_warped_stem", "warped_hyphae", "stripped_warped_hyphae",
                    "dark_prismarine", "conduit", "diamond_ore", "deepslate_diamond_ore"));
            s.colors.put("Magenta", rule(0.82f, 0.18f, 0.78f,
                    "magenta_wool", "magenta_concrete", "magenta_terracotta",
                    "magenta_stained_glass", "magenta_stained_glass_pane", "magenta_carpet",
                    "allium", "lilac", "purple_glazed_terracotta", "magenta_glazed_terracotta"));
            s.colors.put("Coral", rule(1.0f, 0.36f, 0.32f,
                    "fire_coral_block", "fire_coral", "fire_coral_fan", "brain_coral_block",
                    "brain_coral", "brain_coral_fan", "horn_coral_block", "horn_coral",
                    "horn_coral_fan", "pink_wool", "pink_concrete", "orange_wool",
                    "orange_concrete", "terracotta", "red_sand", "red_sandstone",
                    "cut_red_sandstone", "smooth_red_sandstone"));
            s.colors.put("Turquesa", rule(0.12f, 0.72f, 0.68f,
                    "prismarine", "prismarine_bricks", "dark_prismarine", "sea_lantern",
                    "oxidized_copper", "waxed_oxidized_copper", "waxed_oxidized_copper_block",
                    "cyan_wool", "cyan_concrete", "cyan_terracotta", "cyan_stained_glass",
                    "cyan_stained_glass_pane", "cyan_carpet", "warped_planks", "warped_door",
                    "warped_trapdoor", "warped_fence", "warped_fence_gate", "warped_sign",
                    "warped_hanging_sign", "warped_button", "warped_pressure_plate",
                    "warped_slab", "warped_stairs", "warped_roots", "water"));
            
            // Famílias completas de blocos coloridos e materiais com tons semelhantes.
            // Todos os blocos da paleta de tintas: lã, carpete, concreto, terracota,
            // vidro, vidro colorido, velas, bandeiras, camas e caixas de shulker.
            addDyeFamily(s, "Branco", "white");
            addDyeFamily(s, "Cinza", "light_gray");
            addDyeFamily(s, "Cinza", "gray");
            addDyeFamily(s, "Preto", "black");
            addDyeFamily(s, "Marrom", "brown");
            addDyeFamily(s, "Vermelho", "red");
            addDyeFamily(s, "Laranja", "orange");
            addDyeFamily(s, "Amarelo", "yellow");
            addDyeFamily(s, "Verde", "lime");
            addDyeFamily(s, "Verde", "green");
            addDyeFamily(s, "Ciano", "cyan");
            addDyeFamily(s, "Turquesa", "cyan");
            addDyeFamily(s, "Azul", "blue");
            addDyeFamily(s, "Azul Bebê", "light_blue");
            addDyeFamily(s, "Azul Escuro", "blue");
            addDyeFamily(s, "Roxo", "purple");
            addDyeFamily(s, "Magenta", "magenta");
            addDyeFamily(s, "Rosa", "pink");
            addDyeFamily(s, "Coral", "pink");
            add(s, "Verde", "lime_stained_glass_pane", "lime_carpet", "lime_glazed_terracotta",
                    "green_glazed_terracotta", "mossy_cobblestone", "mossy_cobblestone_slab",
                    "mossy_cobblestone_stairs", "mossy_cobblestone_wall", "mossy_stone_bricks",
                    "mossy_stone_brick_slab", "mossy_stone_brick_stairs", "mossy_stone_brick_wall",
                    "vine", "glow_lichen", "big_dripleaf", "small_dripleaf", "azalea", "flowering_azalea",
                    "spruce_leaves", "jungle_leaves", "dark_oak_leaves", "mangrove_leaves");
            add(s, "Vermelho", "red_glazed_terracotta", "red_sand", "red_sandstone",
                    "cut_red_sandstone", "smooth_red_sandstone", "crimson_stem", "stripped_crimson_stem",
                    "crimson_hyphae", "stripped_crimson_hyphae", "crimson_nylium", "shroomlight",
                    "red_mushroom_block", "poppy", "rose_bush", "red_tulip", "beetroot", "sweet_berries");
            add(s, "Azul", "blue_glazed_terracotta", "blue_orchid", "cornflower", "lapis_ore",
                    "deepslate_lapis_ore", "soul_soil", "soul_sand", "soul_fire", "soul_torch",
                    "soul_lantern", "soul_campfire", "blue_ice", "tube_coral_block", "tube_coral");
            add(s, "Amarelo", "yellow_glazed_terracotta", "horn_coral_block", "horn_coral",
                    "horn_coral_fan", "dead_bush", "hay_block", "ochre_froglight", "bee_nest",
                    "honeycomb_block", "honey_block", "birch_sapling", "dandelion", "sunflower");
            add(s, "Branco", "white_glazed_terracotta", "white_tulip", "oxeye_daisy", "azure_bluet",
                    "lily_of_the_valley", "white_banner", "white_candle", "white_bed",
                    "white_shulker_box", "white_glazed_terracotta", "target");
            add(s, "Ciano", "cyan_glazed_terracotta", "cyan_candle", "cyan_banner",
                    "cyan_bed", "cyan_shulker_box", "lightning_rod", "prismarine_slab",
                    "prismarine_stairs", "prismarine_wall", "prismarine_brick_slab",
                    "prismarine_brick_stairs", "dark_prismarine_slab", "dark_prismarine_stairs");
            add(s, "Rosa", "pink_glazed_terracotta", "pink_candle", "pink_banner", "pink_bed",
                    "pink_shulker_box", "pink_petals", "pink_tulip", "cherry_sapling",
                    "cherry_leaves", "cherry_log", "stripped_cherry_log", "cherry_wood",
                    "stripped_cherry_wood", "cherry_planks", "cherry_slab", "cherry_stairs");
            add(s, "Marrom", "brown_glazed_terracotta", "brown_candle", "brown_banner",
                    "brown_bed", "brown_shulker_box", "spruce_sapling", "jungle_sapling",
                    "dark_oak_sapling", "mangrove_roots", "muddy_mangrove_roots", "brown_mushroom",
                    "spruce_leaves", "stripped_oak_log", "stripped_spruce_log", "stripped_jungle_log",
                    "stripped_dark_oak_log", "stripped_mangrove_log", "potted_brown_mushroom");
            add(s, "Cinza", "gray_glazed_terracotta", "light_gray_glazed_terracotta",
                    "gray_candle", "light_gray_candle", "gray_banner", "light_gray_banner",
                    "gray_bed", "light_gray_bed", "gray_shulker_box", "light_gray_shulker_box",
                    "smooth_stone", "smooth_stone_slab", "stone_slab", "stone_stairs",
                    "stone_brick_slab", "stone_brick_stairs", "cobblestone_slab", "cobblestone_stairs",
                    "cobblestone_wall", "gravel", "heavy_weighted_pressure_plate", "chain");
            add(s, "Preto", "black_glazed_terracotta", "black_candle", "black_banner", "black_bed",
                    "black_shulker_box", "obsidian", "crying_obsidian", "basalt", "polished_basalt",
                    "smooth_basalt", "blackstone_slab", "blackstone_stairs", "blackstone_wall",
                    "polished_blackstone_slab", "polished_blackstone_stairs", "polished_blackstone_wall",
                    "polished_blackstone_brick_slab", "polished_blackstone_brick_stairs",
                    "polished_blackstone_brick_wall", "respawn_anchor", "ancient_debris");
            add(s, "Laranja", "orange_glazed_terracotta", "orange_candle", "orange_banner",
                    "orange_bed", "orange_shulker_box", "honeycomb_block", "honey_block",
                    "copper_ore", "deepslate_copper_ore", "weathered_copper", "waxed_weathered_copper",
                    "waxed_weathered_copper_block", "exposed_cut_copper", "weathered_cut_copper",
                    "waxed_exposed_copper", "waxed_exposed_cut_copper", "pumpkin_stem");
            add(s, "Roxo", "purple_glazed_terracotta", "purple_candle", "purple_banner",
                    "purple_bed", "purple_shulker_box", "chorus_flower", "chorus_plant",
                    "amethyst_block", "budding_amethyst", "large_amethyst_bud", "medium_amethyst_bud",
                    "small_amethyst_bud", "amethyst_cluster", "purpur_slab", "purpur_stairs",
                    "purpur_pillar", "dragon_head");
            add(s, "Bege", "birch_sapling", "birch_pressure_plate", "birch_button", "birch_door",
                    "birch_trapdoor", "birch_fence", "birch_fence_gate", "birch_sign",
                    "birch_hanging_sign", "birch_slab", "birch_stairs", "sandstone_slab",
                    "sandstone_stairs", "sandstone_wall", "smooth_sandstone_slab",
                    "cut_sandstone_slab", "end_stone_brick_slab", "end_stone_brick_stairs");
            add(s, "Azul Bebê", "light_blue_glazed_terracotta", "light_blue_candle",
                    "light_blue_banner", "light_blue_bed", "light_blue_shulker_box",
                    "blue_orchid", "ice", "packed_ice", "blue_ice", "frosted_ice",
                    "dead_tube_coral_block", "dead_tube_coral", "dead_tube_coral_fan");
            add(s, "Azul Escuro", "blue_glazed_terracotta", "blue_candle", "blue_banner",
                    "blue_bed", "blue_shulker_box", "lapis_ore", "deepslate_lapis_ore",
                    "dark_prismarine", "warped_wart_block", "tube_coral_block", "tube_coral");
            add(s, "Magenta", "magenta_glazed_terracotta", "magenta_candle", "magenta_banner",
                    "magenta_bed", "magenta_shulker_box", "allium", "lilac", "purple_tulip",
                    "spore_blossom", "crying_obsidian");
            add(s, "Coral", "coral_block", "dead_brain_coral_block", "brain_coral_block",
                    "brain_coral_fan", "fire_coral_block", "fire_coral_fan", "horn_coral_block",
                    "horn_coral_fan", "red_sand", "red_sandstone", "pink_petals");
            // Blocos e texturas introduzidos na linha 26.3.
            add(s, "Bege", "poplar_planks", "poplar_log", "stripped_poplar_log",
                    "poplar_door", "poplar_trapdoor", "poplar_shelf", "poplar_sign",
                    "poplar_hanging_sign", "poplar_sapling", "straw_bed");
            add(s, "Laranja", "orange_poplar_leaves");
            add(s, "Amarelo", "yellow_poplar_leaves", "straw_bed");
            add(s, "Vermelho", "red_poplar_leaves", "red_shrub");
            add(s, "Coral", "red_shrub");
            add(s, "Preto", "black_cushion");
            add(s, "Azul", "blue_cushion");
            add(s, "Marrom", "brown_cushion");
            add(s, "Ciano", "cyan_cushion");
            add(s, "Turquesa", "warped_nylium", "warped_fungus", "warped_roots",
                    "warped_stem", "stripped_warped_stem", "warped_hyphae", "stripped_warped_hyphae",
                    "warped_fence", "warped_fence_gate", "warped_door", "warped_trapdoor",
                    "warped_sign", "warped_hanging_sign", "warped_button", "warped_pressure_plate",
                    "warped_slab", "warped_stairs", "prismarine_slab", "prismarine_stairs",
                    "dark_prismarine_slab", "dark_prismarine_stairs", "sea_pickle", "water");
            return s;
        }

        private static void add(Settings settings, String color, String... paths) {
            ColorRule rule = settings.colors.get(color);
            if (rule == null) return;
            if (rule.blocks == null) rule.blocks = new ArrayList<>();
            for (String path : paths) {
                String id = path.startsWith("minecraft:") ? path : "minecraft:" + path.trim();
                if (!rule.blocks.contains(id)) rule.blocks.add(id);
            }
        }

        private static void addDyeFamily(Settings settings, String color, String dye) {
            add(settings, color,
                    dye + "_wool", dye + "_carpet", dye + "_concrete", dye + "_terracotta",
                    dye + "_glazed_terracotta", dye + "_stained_glass",
                    dye + "_stained_glass_pane", dye + "_candle", dye + "_banner",
                    dye + "_wall_banner", dye + "_bed", dye + "_shulker_box");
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
