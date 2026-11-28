package com.industry_defend;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import java.util.function.Function;

public class ModItems {
    public static Item register(ResourceKey<Item> itemKey, Function<Item.Properties, Item> itemFactory, Item.Properties settings) {
        Item item = itemFactory.apply(settings.setId(itemKey));
        Registry.register(BuiltInRegistries.ITEM, itemKey, item);
        return item;
    }
    public static void initialize(){}
    public static final TagKey<Block> CORRECT_FOR_MECHANICAL_DRILL = TagKey.create(Registries.BLOCK, Identifier.fromNamespaceAndPath(ModMain.MOD_ID, "correct_for_mechanical_drill"));
    public static final Item TURRET_BULLET = register(ModIDs.TURRET_BULLET, Item::new, new Item.Properties());
}
