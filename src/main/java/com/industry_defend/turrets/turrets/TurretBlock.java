package com.industry_defend.turrets.turrets;

import com.industry_defend.ModBlockEntities;
import com.industry_defend.turrets.abstracts.AbstractTurretBlock;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class TurretBlock extends AbstractTurretBlock {
    public TurretBlock(Properties settings){
        super(settings);
    }

    @Override
    protected @NonNull MapCodec<? extends BaseEntityBlock> codec(){
        return simpleCodec(TurretBlock::new);
    }
    @Nullable
    @Override
    public BlockEntity newBlockEntity(@NonNull BlockPos pos, @NonNull BlockState state){return new TurretBlockEntity(pos, state);}

    @Override
    protected VoxelShape getVoxelShape() {
        return SHAPE;
    }
    @Override
    protected void createBlockStateDefinition(StateDefinition.@NonNull Builder<Block, BlockState> builder) {}
    private static final VoxelShape SHAPE = Block.box(0,0,0, 16, 6, 16);
    @Override
    public void setPlacedBy(final @NonNull Level level, final @NonNull BlockPos pos, final @NonNull BlockState state, final @Nullable LivingEntity by, final @NonNull ItemStack itemStack){
        if (!level.isClientSide()){
            if (by instanceof ServerPlayer){
                TurretBlockEntity turretBE = (TurretBlockEntity) level.getBlockEntity(pos);
                if (turretBE != null) {
                    turretBE.setBelongsToPlayer(true);
                }
            }
        }
    }
    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(@NonNull Level level, @NonNull BlockState state, @NonNull BlockEntityType<T> type) {
        return createTickerHelper(type, ModBlockEntities.TURRET_BLOCK_ENTITY, TurretBlockEntity::tick);
    }
}
