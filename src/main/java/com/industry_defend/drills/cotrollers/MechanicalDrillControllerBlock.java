package com.industry_defend.drills.cotrollers;

import com.industry_defend.ModBlockEntities;
import com.industry_defend.drills.abstracts.AbstractDrillControllerBlock;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class MechanicalDrillControllerBlock extends AbstractDrillControllerBlock {
    public MechanicalDrillControllerBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected @NonNull MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(MechanicalDrillControllerBlock::new);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(@NonNull BlockPos worldPosition, @NonNull BlockState blockState) {
        return new MechanicalDrillControllerBE(worldPosition, blockState);
    }

    @Override
    protected VoxelShape getVoxelShape() {
        return Block.box(0, 0, 0, 15, 15, 15);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NonNull Level level, @NonNull BlockState state, @NonNull BlockEntityType<T> type) {
        return createTickerHelper(type, ModBlockEntities.MECHANICAL_DRILL_CONTROLLER_BE, MechanicalDrillControllerBE::tick);
    }

}
