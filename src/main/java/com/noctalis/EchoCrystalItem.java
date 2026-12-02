package com.noctalis;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/**
 * Cristal d'Echo.
 *  - Accroupi + clic droit dans le vide : demarre / arrete l'enregistrement.
 *  - Clic droit sur un bloc : pose un double qui rejoue l'enregistrement.
 */
public class EchoCrystalItem extends Item {
    public EchoCrystalItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!level.isClientSide() && player instanceof ServerPlayer sp && player.isShiftKeyDown()) {
            EchoManager.toggleRecording(sp);
            return InteractionResultHolder.success(stack);
        }
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (context.getLevel().isClientSide() || !(player instanceof ServerPlayer sp)) {
            return InteractionResult.SUCCESS;
        }
        if (player.isShiftKeyDown()) {
            EchoManager.toggleRecording(sp);
        } else {
            EchoManager.startPlayback(sp, context.getClickedPos());
        }
        return InteractionResult.SUCCESS;
    }
}
