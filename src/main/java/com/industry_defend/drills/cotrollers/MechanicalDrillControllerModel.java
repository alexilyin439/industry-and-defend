package com.industry_defend.drills.cotrollers;

import com.industry_defend.ModMain;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public class MechanicalDrillControllerModel extends GeoModel<MechanicalDrillControllerBE> {
    @Override
    public @NonNull Identifier getModelResource(@NonNull GeoRenderState geoRenderState) {
        return Identifier.fromNamespaceAndPath(ModMain.MOD_ID, "mechanical_drill");
    }

    @Override
    public @NonNull Identifier getTextureResource(@NonNull GeoRenderState geoRenderState) {
        return Identifier.fromNamespaceAndPath(ModMain.MOD_ID, "textures/block/mechanical_drill_controller.png");
    }

    @Override
    public Identifier getAnimationResource(@NonNull MechanicalDrillControllerBE mechanicalDrillControllerBE) {
        return null;
    }
}
