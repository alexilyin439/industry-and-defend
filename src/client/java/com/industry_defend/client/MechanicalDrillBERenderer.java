package com.industry_defend.client;

import com.industry_defend.drills.cotrollers.MechanicalDrillControllerBE;
import com.industry_defend.drills.cotrollers.MechanicalDrillControllerModel;
import com.geckolib.constant.DataTickets;
import com.geckolib.renderer.GeoBlockRenderer;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;

public class MechanicalDrillBERenderer<R extends BlockEntityRenderState & GeoRenderState> extends GeoBlockRenderer<MechanicalDrillControllerBE, @NonNull R> {
    public MechanicalDrillBERenderer(BlockEntityRendererProvider.Context context) {
        super(context, new MechanicalDrillControllerModel());
    }
    @Override
    public void extractRenderState(@NonNull MechanicalDrillControllerBE blockEntity, @NonNull R renderState, float partialTick, @NonNull Vec3 cameraPos, ModelFeatureRenderer.CrumblingOverlay damageOverlayState) {
        super.extractRenderState(blockEntity, renderState, partialTick, cameraPos, damageOverlayState);
        renderState.addGeckolibData(DataTickets.PACKED_LIGHT, 0xF000F0);
    }
}
