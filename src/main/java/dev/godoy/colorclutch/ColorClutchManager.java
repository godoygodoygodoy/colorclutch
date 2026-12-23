package dev.godoy.colorclutch;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.world.BossEvent;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.nbt.CompoundTag;

import java.util.*;

public final class ColorClutchManager {
    private enum Phase { IDLE, COUNTDOWN, CLEARED }

    private record SavedBlock(BlockState state, CompoundTag blockEntityData) {}

    private static Phase phase = Phase.IDLE;
    private static boolean running;
    private static int ticksToNextRound;
    private static int phaseTicks;
    private static String selectedColor;
    private static final Map<ServerLevel, Map<Long, SavedBlock>> removedBlocks = new LinkedHashMap<>();
    private static final ServerBossEvent bossBar = new ServerBossEvent(UUID.randomUUID(),
            Component.literal("Color Clutch"), BossEvent.BossBarColor.PURPLE, BossEvent.BossBarOverlay.PROGRESS);

    private ColorClutchManager() {}

    public static void start(MinecraftServer server) {
        ColorClutchConfig.reload(server);
        restoreAll(server);
        hideBossBar();
        running = true;
        phase = Phase.IDLE;
        ticksToNextRound = ColorClutchConfig.current.intervalSeconds * 20;
        broadcast(server, "Color Clutch iniciado. Próxima rodada em "
                + ColorClutchConfig.current.intervalSeconds + " segundos.");
    }

    public static void stop(MinecraftServer server) {
        running = false;
        phase = Phase.IDLE;
        ticksToNextRound = 0;
        restoreAll(server);
        hideBossBar();
        clearTitles(server);
        broadcast(server, "Color Clutch encerrado. O mapa foi restaurado.");
    }

    public static void force(MinecraftServer server, String color) {
        restoreAll(server);
        running = false;
        beginCountdown(server, color);
    }

    public static void tick(MinecraftServer server) {
        if (phase == Phase.IDLE) {
            if (!running) return;
            if (--ticksToNextRound <= 0) {
                List<String> colors = ColorClutchConfig.current.colorNames();
                if (colors.isEmpty()) {
                    broadcast(server, "Color Clutch: nenhuma cor configurada.");
                    ticksToNextRound = 20 * 10;
                    return;
                }
                beginCountdown(server, colors.get(server.overworld().getRandom().nextInt(colors.size())));
            }
            return;
        }

        phaseTicks++;
        if (phase == Phase.COUNTDOWN) {
            int totalCountdownTicks = ColorClutchConfig.current.countdownSeconds * 20;
            int remaining = Math.max(0, (totalCountdownTicks - phaseTicks + 19) / 20);
            bossBar.setProgress(Math.max(0.0f, 1.0f - (float) phaseTicks / totalCountdownTicks));
            if (phaseTicks % 20 == 0 || phaseTicks == 1) {
                int color = rgbColor(selectedColor);
                bossBar.setName(Component.literal("Color Clutch • " + selectedColor + " • " + remaining + "s"));
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    if (remaining <= 15) showCenterCountdown(player, remaining, color);
                    if (remaining <= 3) {
                        playConfiguredSound(player, ColorClutchConfig.current.alertSound, 0.8f, 1.0f + (3 - remaining) * 0.18f);
                    } else {
                        playConfiguredSound(player, ColorClutchConfig.current.rouletteSound, 0.25f, 0.8f + (phaseTicks % 4) * 0.12f);
                    }
                    emitColorParticle(player, selectedColor);
                }
            }
            if (phaseTicks >= totalCountdownTicks) {
                clearUnsafeBlocks(server);
                phase = Phase.CLEARED;
                phaseTicks = 0;
                bossBar.setName(Component.literal("CLUTCH! • " + selectedColor));
                bossBar.setProgress(1.0f);
                clearTitles(server);
                broadcast(server, "CLUTCH! Apenas blocos " + selectedColor + " permaneceram.");
                for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                    playConfiguredSound(player, ColorClutchConfig.current.clearSound, 0.7f, 1.25f);
                }
            }
        } else if (phase == Phase.CLEARED
                && phaseTicks >= ColorClutchConfig.current.restoreDelaySeconds * 20) {
            restoreAll(server);
            hideBossBar();
            clearTitles(server);
            phase = Phase.IDLE;
            phaseTicks = 0;
            broadcast(server, "Mapa restaurado. Prepare-se para a próxima cor.");
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                playConfiguredSound(player, ColorClutchConfig.current.restoreSound, 0.8f, 1.0f);
            }
            if (running) ticksToNextRound = ColorClutchConfig.current.intervalSeconds * 20;
        }
    }

    private static void beginCountdown(MinecraftServer server, String color) {
        selectedColor = color;
        phase = Phase.COUNTDOWN;
        phaseTicks = 0;
        bossBar.setName(Component.literal("Color Clutch • " + color));
        bossBar.setColor(bossBarColor(color));
        bossBar.setProgress(1.0f);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) bossBar.addPlayer(player);
        bossBar.setVisible(true);
        broadcast(server, "A próxima cor é... prepare-se!");
    }

    private static BossEvent.BossBarColor bossBarColor(String color) {
        String normalized = color.toLowerCase(Locale.ROOT);
        if (normalized.contains("vermelho") || normalized.contains("coral")) return BossEvent.BossBarColor.RED;
        if (normalized.contains("verde")) return BossEvent.BossBarColor.GREEN;
        if (normalized.contains("azul") || normalized.contains("ciano") || normalized.contains("turquesa")) return BossEvent.BossBarColor.BLUE;
        if (normalized.contains("amarelo") || normalized.contains("laranja") || normalized.contains("bege")) return BossEvent.BossBarColor.YELLOW;
        if (normalized.contains("rosa") || normalized.contains("magenta")) return BossEvent.BossBarColor.PINK;
        if (normalized.contains("roxo")) return BossEvent.BossBarColor.PURPLE;
        return BossEvent.BossBarColor.WHITE;
    }

    private static void showCenterCountdown(ServerPlayer player, int remaining, int rgb) {
        player.connection.send(new ClientboundSetTitlesAnimationPacket(0, 22, 0));
        player.connection.send(new ClientboundSetTitleTextPacket(
                Component.literal(Integer.toString(remaining)).withStyle(style -> style.withColor(rgb))));
    }

    private static void clearTitles(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            player.connection.send(new net.minecraft.network.protocol.game.ClientboundClearTitlesPacket(false));
        }
    }

    private static void clearUnsafeBlocks(MinecraftServer server) {
        restoreAll(server);
        int radius = ColorClutchConfig.current.radius;
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            ServerLevel level = player.level();
            Map<Long, SavedBlock> levelSnapshots = removedBlocks.computeIfAbsent(level, ignored -> new LinkedHashMap<>());
            BlockPos center = player.blockPosition();
            int minX = center.getX() - radius;
            int maxX = center.getX() + radius;
            int minZ = center.getZ() - radius;
            int maxZ = center.getZ() + radius;

            // First snapshot every block before changing the world. Removing the
            // first Nether portal block can make Minecraft update and erase its
            // neighboring portal blocks, so saving while deleting loses data.
            for (int x = minX; x <= maxX; x++) {
                for (int z = minZ; z <= maxZ; z++) {
                    for (int y = level.getMinY(); y < level.getMaxY(); y++) {
                        BlockPos pos = new BlockPos(x, y, z);
                        if (!level.hasChunkAt(pos)) continue;
                        long key = pos.asLong();
                        if (levelSnapshots.containsKey(key)) continue;

                        BlockState state = level.getBlockState(pos);
                        if (state.isAir() || ColorClutchConfig.current.accepts(selectedColor, state.getBlock())) continue;

                        BlockEntity blockEntity = level.getBlockEntity(pos);
                        CompoundTag blockEntityData = blockEntity == null ? null
                                : blockEntity.saveWithFullMetadata(level.registryAccess());
                        levelSnapshots.put(key, new SavedBlock(state, blockEntityData));
                    }
                }
            }
        }

        // Only after all snapshots exist do we remove the unsafe blocks.
        for (Map.Entry<ServerLevel, Map<Long, SavedBlock>> dimension : removedBlocks.entrySet()) {
            ServerLevel level = dimension.getKey();
            for (Map.Entry<Long, SavedBlock> entry : dimension.getValue().entrySet()) {
                level.setBlock(BlockPos.of(entry.getKey()), Blocks.AIR.defaultBlockState(), 3);
            }
        }
    }

    public static void restoreAll(MinecraftServer server) {
        for (Map.Entry<ServerLevel, Map<Long, SavedBlock>> dimension : removedBlocks.entrySet()) {
            ServerLevel level = dimension.getKey();
            // Restore the frame and all ordinary blocks first. Nether portal
            // blocks are restored last, after their obsidian frame is present.
            for (Map.Entry<Long, SavedBlock> entry : dimension.getValue().entrySet()) {
                if (entry.getValue().state().is(Blocks.NETHER_PORTAL)) continue;
                restoreBlock(level, entry.getKey(), entry.getValue());
            }
            for (Map.Entry<Long, SavedBlock> entry : dimension.getValue().entrySet()) {
                if (!entry.getValue().state().is(Blocks.NETHER_PORTAL)) continue;
                restoreBlock(level, entry.getKey(), entry.getValue());
            }
        }
        removedBlocks.clear();
    }

    private static void restoreBlock(ServerLevel level, long packedPos, SavedBlock saved) {
        BlockPos pos = BlockPos.of(packedPos);
        // Portal states are installed without neighbor updates: otherwise the
        // first restored portal cell can be invalidated before its neighbors exist.
        level.setBlock(pos, saved.state(), saved.state().is(Blocks.NETHER_PORTAL) ? 2 : 3);
        if (saved.blockEntityData() != null) {
            BlockEntity restored = BlockEntity.loadStatic(pos, saved.state(),
                    saved.blockEntityData(), level.registryAccess());
            if (restored != null) level.getChunkAt(pos).setBlockEntity(restored);
        }
    }

    private static void playConfiguredSound(ServerPlayer player, String soundId, float volume, float pitch) {
        if (soundId == null || soundId.isBlank()) return;
        try {
            SoundEvent sound = BuiltInRegistries.SOUND_EVENT.getValue(Identifier.parse(soundId));
            if (sound != null) player.playSound(sound, volume, pitch);
        } catch (RuntimeException exception) {
            ColorClutch.LOGGER.warn("Invalid sound identifier in config: {}", soundId);
        }
    }

    private static void hideBossBar() {
        bossBar.setVisible(false);
        bossBar.removeAllPlayers();
    }

    private static void broadcast(MinecraftServer server, String message) {
        Component notice = Component.literal("[Color Clutch] " + message);
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            player.sendSystemMessage(notice, true);
        }
    }

    private static int rgbColor(String color) {
        ColorClutchConfig.ColorRule rule = ColorClutchConfig.current.colors.get(color);
        if (rule == null) return 0xFFFFFF;
        int r = Math.max(0, Math.min(255, Math.round(rule.red * 255)));
        int g = Math.max(0, Math.min(255, Math.round(rule.green * 255)));
        int b = Math.max(0, Math.min(255, Math.round(rule.blue * 255)));
        return (r << 16) | (g << 8) | b;
    }

    private static void emitColorParticle(ServerPlayer player, String color) {
        if (!ColorClutchConfig.current.particles) return;
        ColorClutchConfig.ColorRule rule = ColorClutchConfig.current.colors.get(color);
        if (rule == null) return;
        DustParticleOptions dust = new DustParticleOptions(rgbColor(color), 1.0f);
        player.level().sendParticles(dust, player.getX(), player.getY() + 1.0,
                player.getZ(), ColorClutchConfig.current.particleCount, 0.55, 0.65, 0.55, 0.025);
    }
}
