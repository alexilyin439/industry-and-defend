package com.industry_defend.drills.cotrollers;

import com.industry_defend.ModBlockEntities;
import com.industry_defend.drills.abstracts.AbstractDrillControllerBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NonNull;

public class MechanicalDrillControllerBE extends AbstractDrillControllerBlockEntity {
    public MechanicalDrillControllerBE(BlockPos worldPosition, BlockState blockState) {
        super(ModBlockEntities.MECHANICAL_DRILL_CONTROLLER_BE, worldPosition, blockState);
    }
    public static void tick(Level level, BlockPos blockPos, BlockState blockState, @NonNull MechanicalDrillControllerBE mechanicalDrillControllerBE) {
        mechanicalDrillControllerBE.checkAndPlacePos();
        mechanicalDrillControllerBE.mine();
        mechanicalDrillControllerBE.checkMining();
    }

    @Override
    protected int getRequiredTime() {
        return 60;
    }
}
