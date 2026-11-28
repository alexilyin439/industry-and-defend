package com.industry_defend.drills.abstracts;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;
import java.util.List;

public class AbstractDrillMainBlockEntity extends BlockEntity {
    public AbstractDrillMainBlockEntity(BlockEntityType<?> type, BlockPos worldPosition, BlockState blockState) {
        super(type, worldPosition, blockState);
    }
    protected List<BlockPos> boundedBlocks = new ArrayList<>();
    public void setBoundedBlocks(List<BlockPos> blockPosList){
        this.boundedBlocks = blockPosList;
        this.setChanged();
    }
}
