package com.industry_defend.turrets.turrets;

import com.industry_defend.ModBlockEntities;
import com.industry_defend.ModEntities;
import com.industry_defend.ModItems;
import com.industry_defend.turrets.projectiles.TurretProjectile;
import com.industry_defend.s2c.TurretProjectileCustomPayload;
import com.industry_defend.turrets.abstracts.AbstractTurretBlockEntity;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;

import java.util.Objects;


public class TurretBlockEntity extends AbstractTurretBlockEntity {
    public TurretBlockEntity(BlockPos pos, BlockState state){
        super(ModBlockEntities.TURRET_BLOCK_ENTITY, pos, state);
    }
    @Override
    public void loadAdditional(@NonNull ValueInput input) {
        super.loadAdditional(input);
    }

    @Override
    public void saveAdditional(@NonNull ValueOutput output) {
        super.saveAdditional(output);
    }
    @Override
    public int getAttackR(){
        return 20;
    }
    @Override
    public void shoot() {
        BlockPos blockPos = this.getBlockPos();
        // getting direction Vec3
        Vec3 startPos = new Vec3(blockPos.getX(),blockPos.getY() + 0.5, blockPos.getZ());
        Vec3 targetPos = this.getTarget().getEyePosition();
        Vec3 direction = targetPos.subtract(startPos).normalize();
        // spawning projectile
        TurretProjectile projectile = new TurretProjectile(ModEntities.TURRET_PROJECTILE, level);
        float speed = projectile.getSpeed();
        projectile.setPos(startPos.x, startPos.y, startPos.z);
        projectile.shoot(direction.x, direction.y, direction.z, speed, 0.0F);
        assert this.level != null;
        this.level.addFreshEntity(projectile);
        this.getItem(0).shrink(1);
        TurretProjectileCustomPayload payload = new TurretProjectileCustomPayload((float) this.getAngleToTarget(), 0, projectile.getId());
        for (ServerPlayer player : PlayerLookup.all(Objects.requireNonNull(this.level.getServer()))){
            if (projectile.getEyePosition().distanceTo(player.getEyePosition()) <= 100){
                ServerPlayNetworking.send(player, payload);
            }
        }
    }


    public static void tick(Level level, BlockPos blockPos, BlockState blockState, @NonNull TurretBlockEntity turretBlockEntity) {
        turretBlockEntity.shootWithReloading();
    }
    @Override
    protected int getReloadTicks() {return 30;}
    @Override
    protected Item getRequiredItemForShoot() {
        return ModItems.TURRET_BULLET;
    }

    @Override
    public float getRotationSpeed() {
        return (float) Math.toRadians(15);
    }
}
