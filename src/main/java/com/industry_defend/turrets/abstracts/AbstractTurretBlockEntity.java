package com.industry_defend.turrets.abstracts;

import com.industry_defend.ModMain;
import com.industry_defend.s2c.TurretCustomPayload;
import com.geckolib.animatable.GeoAnimatable;
import com.geckolib.animatable.GeoBlockEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.util.GeckoLibUtil;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.Objects;

public abstract class AbstractTurretBlockEntity extends BlockEntity implements WorldlyContainer, Container, GeoBlockEntity, GeoAnimatable {
    public AbstractTurretBlockEntity(BlockEntityType<?> type, BlockPos worldPosition, BlockState blockState) {
        super(type, worldPosition, blockState);
    }
    protected Vec3 prevTgPos = new Vec3(0,0,0);
    private float rotation;
    protected String TICKS_KEY = "ticks";
    protected String BELONGS_TO_PLAYER_KEY = "btp";
    private LivingEntity target = null;
    protected int ticksSinceLastShoot = 0;
    protected boolean belongsToPlayer = false;
    protected final NonNullList<ItemStack> items = NonNullList.withSize(1, ItemStack.EMPTY);
    public final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    @Override
    public void registerControllers(AnimatableManager.@NonNull ControllerRegistrar controllers) {}
    @Override
    public @NonNull AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }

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
        this.items.replaceAll(ignored -> ItemStack.EMPTY);
        this.setChanged();
    }
    @Override
    public void setChanged(){super.setChanged();}
    @Override
    public void loadAdditional(@NonNull ValueInput input){
        super.loadAdditional(input);
        this.setBelongsToPlayer(input.getBooleanOr(BELONGS_TO_PLAYER_KEY, false));
        this.ticksSinceLastShoot = input.getIntOr(TICKS_KEY, 0);
        ContainerHelper.loadAllItems(input, this.items);
    }
    @Override
    public void saveAdditional(@NonNull ValueOutput output){
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, this.items);
        output.putBoolean(BELONGS_TO_PLAYER_KEY, this.belongsToPlayer);
        output.putInt(TICKS_KEY, this.ticksSinceLastShoot);
    }
    @Override
    public @NonNull CompoundTag getUpdateTag(final HolderLookup.@NonNull Provider registries){
        CompoundTag tag = super.getUpdateTag(registries);
        tag.putInt(TICKS_KEY, this.ticksSinceLastShoot);
        tag.putBoolean(BELONGS_TO_PLAYER_KEY, this.belongsToPlayer);
        return this.saveWithoutMetadata(registries);
    }
    public abstract void shoot();
    protected void shootWithReloading(){
        if (this.level != null && !this.level.isClientSide()){
            if (this.getItem(0).is(this.getRequiredItemForShoot()) && this.getTarget() != null && this.getRadiusToTarget() < this.getAttackR() && this.getTarget().isAlive() && this.ticksSinceLastShoot >= this.getReloadTicks()){
                this.shoot();
                ModMain.LOGGER.info("");
                this.ticksSinceLastShoot = 0;
            }
            if ((this.getTarget() == null || !this.getTarget().isAlive() || this.getRadiusToTarget() >= this.getAttackR()) && this.ticksSinceLastShoot >= this.getReloadTicks() && this.getItem(0).is(this.getRequiredItemForShoot())){
                this.findTarget();
            }
            this.ticksSinceLastShoot++;
            if (this.getTarget() != null && this.getTarget().isAlive()){
                if (!this.getTarget().getEyePosition().equals(this.prevTgPos)){
                    this.updateRotation();
                }
            }
        }
    }
    public final double getRadiusToTarget(){
        return this.getTarget().getEyePosition().distanceTo(new Vec3(this.getBlockPos()));
    }
    public double getAngleToTarget(){
        if (this.getTarget() != null){
            double dx = this.getTarget().getX() - (this.getBlockPos().getX() + 0.5);
            double dz = this.getTarget().getZ() - (this.getBlockPos().getZ() + 0.5);
            return Math.atan2(-dz, dx);
        }
        return 45;
    }
    public abstract int getAttackR();
    public void setBelongsToPlayer(boolean belongsToPlayer) {
        this.belongsToPlayer = belongsToPlayer;
    }
    public void findTarget(){
        BlockPos pos = this.getBlockPos();
        int r = this.getAttackR();
        if (this.level != null && !this.level.isClientSide()){
            BoundingBox box = BoundingBox.fromCorners(new Vec3i(pos.getX() - r, pos.getY() - r, pos.getZ() - r), new Vec3i(pos.getX() + r, pos.getY() + r, pos.getZ() + r));
            AABB aabb = AABB.of(box);
            List<Mob> targetsList = this.level.getEntitiesOfClass(Mob.class, aabb);
            int counter = 0;
            int minDistInd = -1;
            if (targetsList.isEmpty()){return;}
            double minDist = r + 5;
            double dist;
            for (Mob targ : targetsList){
                Vec3 targetPos = targ.getEyePosition();
                Vec3 blockPos = new Vec3(pos.getX(), pos.getY(), pos.getZ());
                dist = targetPos.distanceTo(blockPos);
                if (dist > r){
                    continue;
                }
                else if (dist < minDist){
                    minDistInd = counter;
                    minDist = dist;
                }
                counter++;
            }
            if (minDistInd != -1){
                this.setTarget(targetsList.get(minDistInd));
            }
        }
    }
    protected abstract int getReloadTicks();
    protected abstract Item getRequiredItemForShoot();

    public LivingEntity getTarget() {
        return target;
    }
    public void setTarget(LivingEntity target){
        if (this.level != null && !this.level.isClientSide()){
            this.target = target;
            TurretCustomPayload payload = new TurretCustomPayload((float) this.getAngleToTarget(), this.getBlockPos().getX(), this.getBlockPos().getY(), this.getBlockPos().getZ());
            Collection<ServerPlayer> playersList = PlayerLookup.all(this.level.getServer());
            for (ServerPlayer player : playersList){
                ServerPlayNetworking.send(player, payload);
            }
            this.prevTgPos = target.getEyePosition();
        }
        this.setChanged();
    }
    public float getRotation(){
        return this.rotation;
    }
    public void setRotation(final float rotation){
        ModMain.LOGGER.info("{} set rotation", rotation);
        this.rotation = rotation;
        if (this.level != null){
            this.level.sendBlockUpdated(this.worldPosition, this.getBlockState(), this.getBlockState(), 3);
            this.setChanged();
        }
    }
    private void updateRotation(){
        TurretCustomPayload payload = new TurretCustomPayload((float) this.getAngleToTarget(), this.getBlockPos().getX(), this.getBlockPos().getY(), this.getBlockPos().getZ());
        assert this.level != null;
        Collection<ServerPlayer> playersList = PlayerLookup.all(Objects.requireNonNull(this.level.getServer()));
        for (ServerPlayer player : playersList){
            ServerPlayNetworking.send(player, payload);
        }
        this.prevTgPos = this.getTarget().getEyePosition();
    }
    public abstract float getRotationSpeed();
}
