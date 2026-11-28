package com.industry_defend.turrets.turrets;

import com.industry_defend.ModMain;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public class TurretModel extends GeoModel<TurretBlockEntity> {
    public TurretModel(){
        ModMain.LOGGER.info("TurretModel created!");
    }
    @Override
    public @NonNull Identifier getModelResource(@NonNull GeoRenderState renderState) {
        return Identifier.fromNamespaceAndPath(ModMain.MOD_ID, "turret");
    }
    private static final Identifier TEXTURE =
            Identifier.fromNamespaceAndPath(ModMain.MOD_ID, "textures/block/turret.png");
    @Override
    public @NonNull Identifier getTextureResource(@NonNull GeoRenderState renderState) {
        return TEXTURE;
    }
    private static final Identifier ROTATION_ANIM =
            Identifier.fromNamespaceAndPath(ModMain.MOD_ID, "turret");
    @Override
    public @NonNull Identifier getAnimationResource(@NonNull TurretBlockEntity animatable) {
        ModMain.LOGGER.info("{}{}", ROTATION_ANIM.getPath(), ROTATION_ANIM.getNamespace());
        return ROTATION_ANIM;
    }
}