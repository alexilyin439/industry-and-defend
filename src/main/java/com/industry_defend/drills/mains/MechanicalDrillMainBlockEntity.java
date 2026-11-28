package com.industry_defend.drills.mains;

import com.industry_defend.ModBlockEntities;
import com.industry_defend.drills.abstracts.AbstractDrillMainBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;


public class MechanicalDrillMainBlockEntity extends AbstractDrillMainBlockEntity {
    public MechanicalDrillMainBlockEntity(BlockPos worldPosition, BlockState blockState) {
        super(ModBlockEntities.MECHANICAL_DRILL_MAIN_BLOCK_ENTITY, worldPosition, blockState);
    }

}
