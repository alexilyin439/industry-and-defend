package com.industry_defend.drills.abstracts;

import com.industry_defend.ModMain;
import com.industry_defend.ModBlocks;
import com.industry_defend.ModItems;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.util.GeckoLibUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

public abstract class AbstractDrillControllerBlockEntity extends BlockEntity implements GeoAnimatable, Container, WorldlyContainer {
    private int timesMined;
    public AbstractDrillControllerBlockEntity(BlockEntityType<?> type, BlockPos worldPosition, BlockState blockState) {
        super(type, worldPosition, blockState);
    }
    private int ticksSinceLastMining = 0;
    private boolean checkedPos = false;
    protected List<BlockPos> boundedBlocks = new ArrayList<>();
    protected List<BlockPos> blockPosesForMining = new ArrayList<>();
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    protected final NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);
    @Override
    public int @NonNull [] getSlotsForFace(@NonNull Direction direction) {
        return new int[]{0};
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, @NonNull ItemStack itemStack, @Nullable Direction direction) {
        return true;
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, @NonNull ItemStack itemStack, @NonNull Direction direction) {
        return direction == Direction.DOWN;
    }

    @Override
    public int getContainerSize() {
        return this.items.size();
    }

    @Override
    public boolean isEmpty() {
        return items.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public @NonNull ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public @NonNull ItemStack removeItem(int slot, int count) {
        ItemStack stack = items.get(slot);
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }

        if (stack.getCount() <= count) {
            items.set(slot, ItemStack.EMPTY);
            this.setChanged();
            return stack;
        } else {
            ItemStack result = stack.split(count);
            this.setChanged();
            return result;
        }
    }
    @Override
    public @NonNull ItemStack removeItemNoUpdate(int slot) {
        ItemStack stack = items.get(slot);
        items.set(slot, ItemStack.EMPTY);
        return stack;
    }
    @Override
    public void setItem(int slot, @NonNull ItemStack stack) {
        items.set(slot, stack);
        if (stack.getCount() > this.getMaxStackSize()) {
            stack.setCount(this.getMaxStackSize());
        }
        this.setChanged();
    }
    @Override
    public boolean canPlaceItem(int slot, @NonNull ItemStack stack) {
        return true;
    }
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
    @Override
    public boolean stillValid(@NonNull Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        Collections.fill(this.items, ItemStack.EMPTY);
        this.setChanged();
    }
    @Override
    public void setChanged(){super.setChanged();}
    @Override
    public void registerControllers(AnimatableManager.@NonNull ControllerRegistrar controllers) {}
    protected Direction facing;
    //east - positive x, west - negative x, south - positive z, north - negative z
    private final Map<Direction, List<BlockPos>> facingCoefsMap2x2 = Map.of(Direction.EAST, List.of(
            BlockPos.containing(1, 0, 0),
            BlockPos.containing(1, 0, -1),
            BlockPos.containing(0, 0, -1)), Direction.WEST, List.of(
            BlockPos.containing(-1, 0, 0),
            BlockPos.containing(-1, 0, 1),
            BlockPos.containing(0, 0, 1)), Direction.NORTH, List.of(
            BlockPos.containing(0, 0, -1),
            BlockPos.containing(-1, 0, -1),
            BlockPos.containing(-1, 0, 0)), Direction.SOUTH, List.of(
            BlockPos.containing(1, 0, 0),
            BlockPos.containing(1, 0, 1),
            BlockPos.containing(0, 0, 1)
    ));

    @Override
    public @NonNull AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
    protected void checkAndPlacePos(){
        BlockPos thisPos = this.getBlockPos();
        assert level != null;
        if (!level.isClientSide() && !this.checkedPos) {
            boolean destroy = false;
            this.facing = level.getBlockState(thisPos).getValue(AbstractDrillControllerBlock.FACING);
            List<BlockPos> coefs = facingCoefsMap2x2.get(this.facing);
            for (BlockPos blockPos : coefs) {
                BlockPos blockDownPos = thisPos.offset(blockPos);
                BlockPos blockUpPos = thisPos.offset(blockPos.offset(BlockPos.containing(0, 1, 0)));
                if (!this.boundedBlocks.contains(blockDownPos)){
                    this.boundedBlocks.add(blockDownPos);
                }
                if (!this.blockPosesForMining.contains(blockDownPos.offset(BlockPos.containing(0, -1, 0)))){
                    this.blockPosesForMining.add(blockDownPos.offset(BlockPos.containing(0, -1, 0)));
                }
                if (!this.boundedBlocks.contains(blockUpPos)){
                    this.boundedBlocks.add(blockUpPos);
                }
                if ((!level.getBlockState(blockDownPos).equals(Blocks.AIR.defaultBlockState()) && !level.getBlockState(blockDownPos).equals(ModBlocks.MECHANICAL_DRILL_MAIN_BLOCK.defaultBlockState()))
                        || (!level.getBlockState(blockUpPos).equals(Blocks.AIR.defaultBlockState()) && !level.getBlockState(blockUpPos).equals(ModBlocks.MECHANICAL_DRILL_MAIN_BLOCK.defaultBlockState()))) {
                    destroy = true;
                }
            }
            BlockPos upperBlock = thisPos.offset(BlockPos.containing(0, 1, 0));
            if (!this.boundedBlocks.contains(upperBlock)){
                this.boundedBlocks.add(upperBlock);
            }
            if (!this.boundedBlocks.contains(thisPos)){
                this.boundedBlocks.add(thisPos);
            }
            boolean cond = !level.getBlockState(upperBlock).getBlock().equals(Blocks.AIR)
                    && !level.getBlockState(upperBlock).getBlock().equals(ModBlocks.MECHANICAL_DRILL_MAIN_BLOCK);
            if (cond){
                destroy = true;
            }
            if (destroy){
                level.destroyBlock(thisPos, true);
            }
            else {
                for (BlockPos blockPos : coefs){
                    BlockPos blockDownPos = thisPos.offset(blockPos);
                    BlockPos blockUpPos = thisPos.offset(blockPos.offset(BlockPos.containing(0, 1, 0)));
                    level.setBlock(blockDownPos, ModBlocks.MECHANICAL_DRILL_MAIN_BLOCK.defaultBlockState(), 3);
                    level.setBlock(blockUpPos, ModBlocks.MECHANICAL_DRILL_MAIN_BLOCK.defaultBlockState(), 3);
                    if (level.getBlockEntity(blockUpPos) instanceof AbstractDrillMainBlockEntity mainBlockEntity1 && level.getBlockEntity(blockDownPos) instanceof AbstractDrillMainBlockEntity mainBlockEntity2){
                        mainBlockEntity1.setBoundedBlocks(this.boundedBlocks);
                        mainBlockEntity2.setBoundedBlocks(this.boundedBlocks);
                    }
                }
                BlockPos upPos = thisPos.offset(BlockPos.containing(0, 1, 0));
                level.setBlock(upPos, ModBlocks.MECHANICAL_DRILL_MAIN_BLOCK.defaultBlockState(), 3);
                if (level.getBlockEntity(upPos) instanceof AbstractDrillMainBlockEntity mainBlock){
                    mainBlock.setBoundedBlocks(this.boundedBlocks);
                }
            }
            this.checkedPos = true;
        }
    }
    private void incrementTicks(){
        this.ticksSinceLastMining++;
    }
    protected abstract int getRequiredTime();
    protected void mine(){
        if (this.level != null && !this.level.isClientSide()){
            if (this.ticksSinceLastMining >= this.getRequiredTime()){
                boolean minedForIteration = false;
                for (BlockPos miningPos : this.blockPosesForMining){
                    assert this.level != null;
                    ModMain.LOGGER.info(String.valueOf(Blocks.IRON_ORE.defaultBlockState().is(ModItems.CORRECT_FOR_MECHANICAL_DRILL)));
                    if (this.level.getBlockState(miningPos).is(ModItems.CORRECT_FOR_MECHANICAL_DRILL)){
                        if (this.getItem(0).count() == 64){
                            this.ticksSinceLastMining = 0;
                            return;
                        }
                        Item miningItem = Block.getDrops(this.level.getBlockState(miningPos), (ServerLevel) level, miningPos, this.level.getBlockEntity(miningPos)).getFirst().getItem();
                        if (this.getItem(0).is(miningItem)){
                            this.setItem(0, new ItemStack(miningItem, this.getItem(0).count() + 1));
                            minedForIteration = true;
                        }
                        if (this.getItem(0).isEmpty()){
                            this.setItem(0, new ItemStack(miningItem, 1));
                            minedForIteration = true;
                        }
                    }
                }
                if (minedForIteration){
                    this.timesMined++;
                    this.ticksSinceLastMining = 0;
                }
            }
            else this.incrementTicks();
        }
    }
    protected void checkMining(){
        if (this.level != null && !this.level.isClientSide()){
            ModMain.LOGGER.info("Mining {}", this.timesMined);
            if (this.timesMined >= 20){
                for (BlockPos miningPos : this.blockPosesForMining){
                    if (this.level.getBlockState(miningPos).is(ModItems.CORRECT_FOR_MECHANICAL_DRILL)){
                        level.destroyBlock(miningPos, false);
                    }
                }
                this.timesMined = 0;
            }
        }
    }
}
