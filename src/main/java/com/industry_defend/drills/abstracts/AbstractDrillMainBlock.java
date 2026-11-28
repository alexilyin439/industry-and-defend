package com.industry_defend.drills.abstracts;

import com.industry_defend.ModMain;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NonNull;

public abstract class AbstractDrillMainBlock extends BaseEntityBlock {
    public AbstractDrillMainBlock(Properties properties) {
        super(properties);
    }
    @Override
    public void destroy(final @NonNull LevelAccessor level, final @NonNull BlockPos pos, final @NonNull BlockState state){
        if (!level.isClientSide()) {
            BlockEntity upperBe = level.getBlockEntity(pos.offset(BlockPos.containing(0, 1, 0)));
            BlockEntity downBe = level.getBlockEntity(pos.offset(BlockPos.containing(0, -1, 0)));
            if (upperBe instanceof AbstractDrillMainBlockEntity mainBlockEntity) {
                ModMain.LOGGER.info("first {}", mainBlockEntity.boundedBlocks);
                if (mainBlockEntity.boundedBlocks.contains(pos)) {
                    for (BlockPos blockPos : mainBlockEntity.boundedBlocks) {
                        level.destroyBlock(blockPos, true);
                    }
                }
            }
            if (downBe instanceof AbstractDrillMainBlockEntity mainBlockEntity) {
                ModMain.LOGGER.info("sec {}", mainBlockEntity.boundedBlocks);
                if (mainBlockEntity.boundedBlocks.contains(pos)) {
                    for (BlockPos blockPos : mainBlockEntity.boundedBlocks) {
                        level.destroyBlock(blockPos, true);
                    }
                }
            }
            if (downBe instanceof AbstractDrillControllerBlockEntity controllerBlockEntity){
                for (BlockPos blockPos : controllerBlockEntity.boundedBlocks){
                    level.destroyBlock(blockPos, true);
                }
            }
        }
        super.destroy(level, pos, state);
    }
}
