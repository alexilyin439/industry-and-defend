package com.industry_defend.client;

import com.industry_defend.*;
import com.industry_defend.s2c.TurretProjectileCustomPayload;
import com.industry_defend.turrets.projectiles.TurretProjectile;
import com.industry_defend.turrets.projectiles.TurretProjectileModel;
import com.geckolib.animation.state.BoneSnapshot;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.renderer.GeoEntityRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.ApiStatus;
import org.jspecify.annotations.NonNull;

import java.util.Optional;

public class TurretProjectileRenderer<R extends EntityRenderState & GeoRenderState> extends GeoEntityRenderer<TurretProjectile, @NonNull R> {
    public TurretProjectileRenderer(EntityRendererProvider.Context context) {
        super(context, new TurretProjectileModel());
    }
    private final DataTicket<Float> angleGTicket = DataTicket.create("angle_g", Float.class);
    private final DataTicket<Float> angleVTicket = DataTicket.create("angle_v", Float.class);
    @ApiStatus.OverrideOnly
    @Override
    public void extractRenderState(@NonNull TurretProjectile entity, @NonNull R entityRenderState, float partialTick) {
        super.extractRenderState(entity, entityRenderState, partialTick);
        entityRenderState.addGeckolibData(angleGTicket, entity.getAngleG());
        entityRenderState.addGeckolibData(angleVTicket, entity.getAngleV());
    }
    private static void setRotByAngleV(float angleV, BoneSnapshot snapshot){
        snapshot.setRotX(angleV);
    }
    @Override
    public void adjustModelBonesForRender(@NonNull RenderPassInfo<@NonNull R> renderPassInfo, @NonNull BoneSnapshots snapshots) {
        super.adjustModelBonesForRender(renderPassInfo, snapshots);
        BoneSnapshot bb_main = null;
        Optional<BoneSnapshot> sn = snapshots.get("bb_main");
        if (sn.isPresent()){
            bb_main = sn.get();
        }
        assert bb_main != null;
        Float angleG = renderPassInfo.renderState().getGeckolibData(angleGTicket);
        if (angleG != null){
            bb_main.setRotY(angleG);
            ModMain.LOGGER.info("{} {}", angleG, bb_main.getRotY());
        }
    }
    public static void handle(TurretProjectileCustomPayload payload, ClientPlayNetworking.Context context){
        context.client().execute(() -> {
            Entity entity = context.player().level().getEntity(payload.entityId());
            if (entity instanceof TurretProjectile projectile){
                projectile.setAngleV(payload.angleV());
                projectile.setAngleG(payload.angleG());
            }
        });
    }
}
