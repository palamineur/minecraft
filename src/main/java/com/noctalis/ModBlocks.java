package com.noctalis;

import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DropExperienceBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(Noctalis.MODID);

    public static final DeferredBlock<Block> NOCTIUM_ORE = ore("noctium_ore");
    public static final DeferredBlock<Block> LUMINE_ORE = ore("lumine_ore");
    public static final DeferredBlock<Block> CENDRITE_ORE = ore("cendrite_ore");
    public static final DeferredBlock<Block> GIVRITE_ORE = ore("givrite_ore");

    private static DeferredBlock<Block> ore(String name) {
        return BLOCKS.register(name, () -> new DropExperienceBlock(
                UniformInt.of(2, 5),
                BlockBehaviour.Properties.ofFullCopy(Blocks.IRON_ORE)));
    }
}
