package com.industry_defend.client;

import com.industry_defend.turrets.turrets.TurretBlockEntity;
import com.industry_defend.turrets.turrets.TurretModel;
import com.geckolib.renderer.base.GeoRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;


public class TurretBlockEntityRenderer<R extends BlockEntityRenderState & GeoRenderState> extends AbstractTurretBERenderer<TurretBlockEntity, R> {
    public TurretBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        super(context, new TurretModel());
    }
}
