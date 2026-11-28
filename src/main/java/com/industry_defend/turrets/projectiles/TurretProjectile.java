package com.industry_defend.turrets.projectiles;
import com.geckolib.animatable.GeoEntity;
import com.geckolib.animatable.instance.AnimatableInstanceCache;
import com.geckolib.animatable.manager.AnimatableManager;
import com.geckolib.util.GeckoLibUtil;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;

public class TurretProjectile extends Projectile implements GeoEntity {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
    private float angleG = 0;
    private float angleV = 0;
    public TurretProjectile(EntityType<? extends Projectile> entityType, Level level){
        super(entityType, level);
    }

    public void setAngleG(float angleG){
        this.angleG = angleG;
    }
    public void setAngleV(float angleV){
        this.angleV = angleV;
    }
    public float getAngleG(){
        return this.angleG;
    }
    public float getAngleV(){
        return this.angleV;
    }
    @Override
    public void registerControllers(AnimatableManager.@NonNull ControllerRegistrar controllers) {}

    @Override
    public @NonNull AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
    @Override
    protected void onHit(@NonNull HitResult hitResult){
        super.onHit(hitResult);
        this.discard();
    }
    @Override
    protected void onHitEntity(final @NonNull EntityHitResult hitResult){
        if (!this.level().isClientSide()){
            Entity entityHit = hitResult.getEntity();
            ServerLevel serverLevel = (ServerLevel) this.level();
            if (entityHit instanceof LivingEntity living){
                living.hurtServer(serverLevel, serverLevel.damageSources().magic(), 10.0F);
            }
        }
    }
    public float getSpeed(){
        return 2.0F;
    }
    @Override
    protected void defineSynchedData(SynchedEntityData.@NonNull Builder entityData) {}
    @Override
    public void tick() {
        this.baseTick();
        if (this.tickCount > 200) {
            this.discard();
        }
        if (this.tickCount > 1) {
            HitResult hitresult = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
            if (hitresult.getType() != HitResult.Type.MISS) {
                this.onHit(hitresult);
                return;
            }
        }
        Vec3 delta = this.getDeltaMovement();
        this.setPos(this.getX() + delta.x, this.getY() + delta.y, this.getZ() + delta.z);

        // Добавляем гравитацию
        if (!this.isNoGravity()) {
            this.setDeltaMovement(delta.add(0, -0.01, 0));
        }

        // Обновляем вращение
        this.updateRotation();
    }
}
