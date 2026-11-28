package com.industry_defend;

import com.industry_defend.drills.cotrollers.MechanicalDrillControllerBlock;
import com.industry_defend.drills.mains.MechanicalDrillMainBlock;
import com.industry_defend.turrets.turrets.TurretBlock;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Function;

public class ModBlocks {
    private static Block register(String name, String itemName, Function<BlockBehaviour.Properties, Block> blockFactory, BlockBehaviour.Properties properties, boolean shouldRegisterItem){
        ResourceKey<Block> blockKey = keyOfBlock(name);
        Block block = blockFactory.apply(properties.setId(blockKey));
        if (shouldRegisterItem){
            ResourceKey<Item> itemKey = keyOfItem(itemName);
            BlockItem blockItem = new BlockItem(block, new Item.Properties().setId(itemKey).useBlockDescriptionPrefix());
            Registry.register(BuiltInRegistries.ITEM, itemKey, blockItem);
        }
        return Registry.register(BuiltInRegistries.BLOCK, blockKey, block);
    }
    private static ResourceKey<Block> keyOfBlock(String name){
        return ResourceKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(ModMain.MOD_ID, name));
    }
    private static ResourceKey<Item> keyOfItem(String name){
        return ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(ModMain.MOD_ID, name));
    }
    public static void initialize(){}
    public static final Block MECHANICAL_DRILL_MAIN_BLOCK = register("mechanical_drill_main", "", MechanicalDrillMainBlock::new, BlockBehaviour.Properties.of().sound(SoundType.STONE).strength(1.5F), false);
    public static final Block MECHANICAL_DRILL = register("mechanical_drill_controller", "mechanical_drill", MechanicalDrillControllerBlock::new, BlockBehaviour.Properties.of().sound(SoundType.STONE).strength(1.5F), true);
    public static final Block TURRET_BLOCK = register("turret", "turret", TurretBlock::new, BlockBehaviour.Properties.of().sound(SoundType.STONE).strength(1.5F), true);
}
