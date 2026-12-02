package com.noctalis;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Mecanique "Echo" : enregistre les blocs casses pendant 20 secondes,
 * puis un double rejoue la meme sequence ailleurs, en boucle.
 * Les donnees ne sont pas sauvegardees : elles disparaissent a l'arret du serveur.
 */
@EventBusSubscriber(modid = Noctalis.MODID)
public class EchoManager {
    public static final int LENGTH_TICKS = 20 * 20;
    public static final int LOOPS = 5;
    public static final int MAX_PLAYBACKS_PER_PLAYER = 3;

    private record Step(int tick, int dx, int dy, int dz) {}

    private static class Recording {
        final int startTick;
        BlockPos origin;
        final List<Step> steps = new ArrayList<>();
        Recording(int startTick) { this.startTick = startTick; }
    }

    private static class Playback {
        final UUID owner;
        final ResourceKey<Level> dimension;
        final BlockPos anchor;
        final List<Step> steps;
        final int startTick;
        Playback(UUID owner, ResourceKey<Level> dimension, BlockPos anchor, List<Step> steps, int startTick) {
            this.owner = owner; this.dimension = dimension; this.anchor = anchor;
            this.steps = steps; this.startTick = startTick;
        }
    }

    private static final Map<UUID, Recording> RECORDING = new HashMap<>();
    private static final Map<UUID, List<Step>> SAVED = new HashMap<>();
    private static final List<Playback> PLAYBACKS = new ArrayList<>();

    public static void toggleRecording(ServerPlayer player) {
        UUID id = player.getUUID();
        if (RECORDING.containsKey(id)) {
            stopRecording(player);
            return;
        }
        RECORDING.put(id, new Recording(player.server.getTickCount()));
        player.displayClientMessage(Component.translatable("message.noctalis.echo_start"), true);
    }

    private static void stopRecording(ServerPlayer player) {
        Recording rec = RECORDING.remove(player.getUUID());
        if (rec == null) return;
        SAVED.put(player.getUUID(), rec.steps);
        player.displayClientMessage(
                Component.translatable("message.noctalis.echo_saved", rec.steps.size()), true);
    }

    public static void startPlayback(ServerPlayer player, BlockPos anchor) {
        List<Step> steps = SAVED.get(player.getUUID());
        if (steps == null || steps.isEmpty()) {
            player.displayClientMessage(Component.translatable("message.noctalis.echo_empty"), true);
            return;
        }
        long mine = PLAYBACKS.stream().filter(p -> p.owner.equals(player.getUUID())).count();
        if (mine >= MAX_PLAYBACKS_PER_PLAYER) {
            player.displayClientMessage(Component.translatable("message.noctalis.echo_limit"), true);
            return;
        }
        PLAYBACKS.add(new Playback(player.getUUID(), player.level().dimension(),
                anchor.immutable(), steps, player.server.getTickCount()));
        player.displayClientMessage(Component.translatable("message.noctalis.echo_play"), true);
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        Recording rec = RECORDING.get(player.getUUID());
        if (rec == null) return;
        BlockPos pos = event.getPos();
        if (rec.origin == null) rec.origin = pos.immutable();
        int tick = player.server.getTickCount() - rec.startTick;
        rec.steps.add(new Step(tick,
                pos.getX() - rec.origin.getX(),
                pos.getY() - rec.origin.getY(),
                pos.getZ() - rec.origin.getZ()));
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        MinecraftServer server = event.getServer();
        int now = server.getTickCount();

        // Fin automatique de l'enregistrement apres 20 s
        Iterator<Map.Entry<UUID, Recording>> it = RECORDING.entrySet().iterator();
        List<ServerPlayer> toStop = new ArrayList<>();
        while (it.hasNext()) {
            Map.Entry<UUID, Recording> e = it.next();
            if (now - e.getValue().startTick >= LENGTH_TICKS) {
                ServerPlayer p = server.getPlayerList().getPlayer(e.getKey());
                if (p != null) toStop.add(p); else it.remove();
            }
        }
        toStop.forEach(EchoManager::stopRecording);

        // Lecture des doubles
        Iterator<Playback> pit = PLAYBACKS.iterator();
        while (pit.hasNext()) {
            Playback pb = pit.next();
            int elapsed = now - pb.startTick;
            if (elapsed >= LENGTH_TICKS * LOOPS) { pit.remove(); continue; }
            ServerLevel level = server.getLevel(pb.dimension);
            if (level == null) { pit.remove(); continue; }

            int inLoop = elapsed % LENGTH_TICKS;
            for (Step s : pb.steps) {
                if (s.tick() != inLoop) continue;
                BlockPos target = pb.anchor.offset(s.dx(), s.dy(), s.dz());
                BlockState state = level.getBlockState(target);
                if (state.isAir() || state.getDestroySpeed(level, target) < 0) continue;
                level.sendParticles(ParticleTypes.REVERSE_PORTAL,
                        target.getX() + 0.5, target.getY() + 0.5, target.getZ() + 0.5, 12, 0.3, 0.3, 0.3, 0.05);
                level.destroyBlock(target, true);
            }
        }
    }
}
