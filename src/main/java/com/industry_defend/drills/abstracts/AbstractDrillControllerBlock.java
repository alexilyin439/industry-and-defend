package com.industry_defend.drills.abstracts;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public abstract class AbstractDrillControllerBlock extends BaseEntityBlock implements EntityBlock {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

    protected AbstractDrillControllerBlock(Properties properties) {
        super(properties);
    }
    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(
                FACING,
                context.getHorizontalDirection()
        );
    }
    @Override
    protected abstract @NonNull MapCodec<? extends BaseEntityBlock> codec();

    @Override
    public @Nullable
    abstract BlockEntity newBlockEntity(@NonNull BlockPos worldPosition, @NonNull BlockState blockState);
    @Override
    public void destroy(final @NonNull LevelAccessor level, final @NonNull BlockPos pos, final @NonNull BlockState state){
        super.destroy(level, pos, state);
        if (!level.isClientSide()) {
            BlockEntity be = level.getBlockEntity(pos.offset(BlockPos.containing(0, 1, 0)));
            if (be instanceof AbstractDrillMainBlockEntity mainBlockEntity) {
                for (BlockPos blockPos : mainBlockEntity.boundedBlocks) {
                    level.destroyBlock(blockPos, true);
                }
            }
        }
    }
    protected abstract VoxelShape getVoxelShape();
    @Override
    public @NonNull VoxelShape getCollisionShape(@NonNull BlockState state, @NonNull BlockGetter world, @NonNull BlockPos pos, @NonNull CollisionContext context){
        return this.getVoxelShape();
    }
    @Override
    public @NonNull VoxelShape getVisualShape(@NonNull BlockState state, @NonNull BlockGetter world, @NonNull BlockPos pos, @NonNull CollisionContext context) {
        return this.getVoxelShape();
    }
    @Override
    public @NonNull VoxelShape getShape(@NonNull BlockState state, @NonNull BlockGetter world, @NonNull BlockPos pos, @NonNull CollisionContext context){
        return this.getVoxelShape();
    }
}
