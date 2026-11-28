package com.industry_defend;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

public class ModIDs {
    public static ResourceKey<Item> create(String name) {
        return ResourceKey.create(Registries.ITEM, Identifier.fromNamespaceAndPath(ModMain.MOD_ID, name));
    }
    public static final ResourceKey<Item> TURRET_BULLET = create("turret_bullet");
}
