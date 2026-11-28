package com.industry_defend;

import com.industry_defend.drills.cotrollers.MechanicalDrillControllerBE;
import com.industry_defend.drills.mains.MechanicalDrillMainBlockEntity;
import com.industry_defend.turrets.turrets.TurretBlockEntity;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;

public class ModBlockEntities {
    public static final BlockEntityType<TurretBlockEntity> TURRET_BLOCK_ENTITY = register("turret", TurretBlockEntity::new, ModBlocks.TURRET_BLOCK);
    public static final BlockEntityType<MechanicalDrillControllerBE> MECHANICAL_DRILL_CONTROLLER_BE = register("mechanical_drill", MechanicalDrillControllerBE::new, ModBlocks.MECHANICAL_DRILL);
    public static final BlockEntityType<MechanicalDrillMainBlockEntity> MECHANICAL_DRILL_MAIN_BLOCK_ENTITY = register("mechanical_drill_main", MechanicalDrillMainBlockEntity::new, ModBlocks.MECHANICAL_DRILL_MAIN_BLOCK);
    private static <T extends BlockEntity> BlockEntityType<T> register(String name, FabricBlockEntityTypeBuilder.Factory<? extends T> entityFactory, Block... blocks){
        Identifier id = Identifier.fromNamespaceAndPath(ModMain.MOD_ID, name);
        return Registry.register(BuiltInRegistries.BLOCK_ENTITY_TYPE, id, FabricBlockEntityTypeBuilder.<T>create(entityFactory, blocks).build());
    }
    public static void initialize(){}
}
