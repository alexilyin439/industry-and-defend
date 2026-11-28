package com.industry_defend.turrets.projectiles;

import com.industry_defend.ModMain;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public class TurretProjectileModel extends GeoModel<TurretProjectile> {
    @Override
    public @NonNull Identifier getModelResource(@NonNull GeoRenderState renderState) {
        return Identifier.fromNamespaceAndPath(ModMain.MOD_ID, "turret_projectile");
    }

    @Override
    public @NonNull Identifier getTextureResource(@NonNull GeoRenderState renderState) {
        return Identifier.fromNamespaceAndPath(ModMain.MOD_ID, "textures/entity/turret_projectile.png");
    }

    @Override
    public @Nullable Identifier getAnimationResource(@NonNull TurretProjectile animatable) {
        return null;
    }
}
