package com.industry_defend;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.references.BlockItemIds;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.CompletableFuture;

public class ModBlockTagProvider extends FabricTagsProvider.BlockTagsProvider {
    public ModBlockTagProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookupFuture) {
        super(output, registryLookupFuture);
    }
    @Override
    protected void addTags(HolderLookup.@NonNull Provider provider) {
        builder(ModItems.CORRECT_FOR_MECHANICAL_DRILL)
                .add(BlockItemIds.IRON_ORE)
                .add(BlockItemIds.GOLD_ORE)
                .add(BlockItemIds.DIAMOND_ORE)
                .add(BlockItemIds.EMERALD_ORE)
                .add(BlockItemIds.NETHER_GOLD_ORE)
                .add(BlockItemIds.DEEPSLATE_IRON_ORE)
                .add(BlockItemIds.DEEPSLATE_GOLD_ORE)
                .add(BlockItemIds.DEEPSLATE_EMERALD_ORE)
                .add(BlockItemIds.COAL_ORE)
                .add(BlockItemIds.DEEPSLATE_COAL_ORE)
                .add(BlockItemIds.DEEPSLATE_DIAMOND_ORE)
                .setReplace(true);
    }
}
