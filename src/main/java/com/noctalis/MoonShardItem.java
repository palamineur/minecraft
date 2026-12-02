package com.noctalis;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;

/** Un clic droit envoie le joueur vers Noctalis, ou le ramene dans l'Overworld. */
public class MoonShardItem extends Item {
    public static final ResourceKey<Level> NOCTALIS = ResourceKey.create(
            Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath(Noctalis.MODID, "noctalis"));

    public MoonShardItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide() || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
        }

        ServerLevel target = level.dimension().equals(NOCTALIS)
                ? serverPlayer.server.overworld()
                : serverPlayer.server.getLevel(NOCTALIS);
        if (target == null) {
            serverPlayer.displayClientMessage(Component.translatable("message.noctalis.no_dimension"), true);
            return InteractionResultHolder.fail(stack);
        }

        int x = serverPlayer.getBlockX();
        int z = serverPlayer.getBlockZ();
        target.getChunk(x >> 4, z >> 4); // genere le chunk d'arrivee
        int y = target.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);

        serverPlayer.teleportTo(target, x + 0.5, y + 1, z + 0.5, serverPlayer.getYRot(), serverPlayer.getXRot());
        serverPlayer.getCooldowns().addCooldown(this, 100);
        return InteractionResultHolder.success(stack);
    }
}
