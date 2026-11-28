package com.industry_defend.turrets.abstracts;

import com.geckolib.animatable.GeoBlockEntity;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public abstract class AbstractTurretModel<T extends AbstractTurretBlockEntity & GeoBlockEntity> extends GeoModel<@NonNull T> {
    @Override
    public abstract Identifier getModelResource(@NonNull GeoRenderState renderState);

    @Override
    public abstract Identifier getTextureResource(@NonNull GeoRenderState renderState);

    @Override
    public abstract Identifier getAnimationResource(@NonNull T animatable);
}
