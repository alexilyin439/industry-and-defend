package com.industry_defend.drills.mains;

import com.industry_defend.drills.abstracts.AbstractDrillMainBlock;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class MechanicalDrillMainBlock extends AbstractDrillMainBlock {
    public MechanicalDrillMainBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected @NonNull MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(MechanicalDrillMainBlock::new);
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(@NonNull BlockPos worldPosition, @NonNull BlockState blockState) {
        return new MechanicalDrillMainBlockEntity(worldPosition, blockState);
    }
}