package com.noctalis;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.common.SimpleTier;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(Noctalis.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Noctalis.MODID);

    // Niveau diamant, plus durable et plus rapide
    public static final Tier NOCTIUM_TIER = new SimpleTier(
            BlockTags.INCORRECT_FOR_DIAMOND_TOOL, 3200, 10.0f, 4.0f, 15,
            () -> Ingredient.of(ModItems.NOCTIUM_INGOT.get()));

    // Materiaux
    public static final DeferredItem<Item> NOCTIUM_INGOT = ITEMS.registerSimpleItem("noctium_ingot");
    public static final DeferredItem<Item> LUMINE_DUST = ITEMS.registerSimpleItem("lumine_dust");
    public static final DeferredItem<Item> CENDRITE_INGOT = ITEMS.registerSimpleItem("cendrite_ingot");
    public static final DeferredItem<Item> GIVRITE_SHARD = ITEMS.registerSimpleItem("givrite_shard");

    // Blocs
    public static final DeferredItem<BlockItem> NOCTIUM_ORE = ITEMS.registerSimpleBlockItem("noctium_ore", ModBlocks.NOCTIUM_ORE);
    public static final DeferredItem<BlockItem> LUMINE_ORE = ITEMS.registerSimpleBlockItem("lumine_ore", ModBlocks.LUMINE_ORE);
    public static final DeferredItem<BlockItem> CENDRITE_ORE = ITEMS.registerSimpleBlockItem("cendrite_ore", ModBlocks.CENDRITE_ORE);
    public static final DeferredItem<BlockItem> GIVRITE_ORE = ITEMS.registerSimpleBlockItem("givrite_ore", ModBlocks.GIVRITE_ORE);

    // Outils
    public static final DeferredItem<Item> NOCTIUM_SWORD = ITEMS.register("noctium_sword",
            () -> new SwordItem(NOCTIUM_TIER, new Item.Properties()
                    .attributes(SwordItem.createAttributes(NOCTIUM_TIER, 3, -2.4f))));
    public static final DeferredItem<Item> NOCTIUM_PICKAXE = ITEMS.register("noctium_pickaxe",
            () -> new PickaxeItem(NOCTIUM_TIER, new Item.Properties()
                    .attributes(PickaxeItem.createAttributes(NOCTIUM_TIER, 1.0f, -2.8f))));

    // Objets speciaux
    public static final DeferredItem<Item> MOON_SHARD = ITEMS.register("moon_shard",
            () -> new MoonShardItem(new Item.Properties().stacksTo(1)));
    public static final DeferredItem<Item> ECHO_CRYSTAL = ITEMS.register("echo_crystal",
            () -> new EchoCrystalItem(new Item.Properties().stacksTo(1)));

    public static final DeferredItem<Item> ECLIPSE_GUARDIAN_SPAWN_EGG = ITEMS.register("eclipse_guardian_spawn_egg",
            () -> new DeferredSpawnEggItem(ModEntities.ECLIPSE_GUARDIAN, 0x1b1448, 0x9a85ff, new Item.Properties()));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("noctalis",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.noctalis"))
                    .icon(() -> NOCTIUM_INGOT.get().getDefaultInstance())
                    .displayItems((params, output) ->
                            ITEMS.getEntries().forEach(entry -> output.accept(entry.get())))
                    .build());
}
