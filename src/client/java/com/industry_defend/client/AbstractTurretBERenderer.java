package com.industry_defend.client;

import com.industry_defend.turrets.abstracts.AbstractTurretBlockEntity;
import org.joml.Math;
import com.industry_defend.s2c.TurretCustomPayload;
import com.geckolib.animation.state.BoneSnapshot;
import com.geckolib.constant.dataticket.DataTicket;
import com.geckolib.model.GeoModel;
import com.geckolib.renderer.GeoBlockRenderer;
import com.geckolib.renderer.base.BoneSnapshots;
import com.geckolib.renderer.base.GeoRenderState;
import com.geckolib.renderer.base.RenderPassInfo;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

public abstract class AbstractTurretBERenderer<T extends AbstractTurretBlockEntity, R extends BlockEntityRenderState & GeoRenderState> extends GeoBlockRenderer<@NonNull T, @NonNull R> {
    public AbstractTurretBERenderer(BlockEntityRendererProvider.Context context, GeoModel<T> model) {
        super(context, model);
    }
    protected float current = 0.0f;
    private final DataTicket<Float> SPEED_TICKET = DataTicket.create("speed_ticket", Float.class);
    private final DataTicket<Float> ROTATION_TICKET = DataTicket.create("rotation_ticket", Float.class);
    @Override
    public void adjustModelBonesForRender(@NonNull RenderPassInfo<@NonNull R> renderPassInfo, @NonNull BoneSnapshots snapshots) {
        super.adjustModelBonesForRender(renderPassInfo, snapshots);
        R state = renderPassInfo.renderState();
        float target_rotation = normalizeAngle(state.getGeckolibData(ROTATION_TICKET));
        float rotation_speed = state.getGeckolibData(SPEED_TICKET);
        this.current = normalizeAngle(this.current);
        if (snapshots.get("head").isPresent()){
            BoneSnapshot head = snapshots.get("head").get();
            float smoothAngle = this.current + (calcAngle(target_rotation, this.current, rotation_speed) - this.current) * state.getPartialTick();
            smoothAngle = normalizeAngle(smoothAngle);
            head.setRotY(smoothAngle);
            this.current = head.getRotY();
        }
    }
    @Override
    public void submit(@NonNull R renderState, @NonNull PoseStack poseStack,
                       @NonNull SubmitNodeCollector renderTasks, @NonNull CameraRenderState cameraRenderState) {
        super.submit(renderState, poseStack, renderTasks, cameraRenderState);
    }
    @Override
    protected void tryRotateByBlockstate(@NonNull RenderPassInfo<@NonNull R> renderPassInfo,
                                         @NonNull PoseStack poseStack) {
        super.tryRotateByBlockstate(renderPassInfo, poseStack);
    }
    public static void handle(TurretCustomPayload payload, ClientPlayNetworking.Context context){
        context.client().execute(() -> {
            BlockEntity be = context.player().level().getBlockEntity(BlockPos.containing(payload.x(), payload.y(), payload.z()));
            if (be instanceof AbstractTurretBlockEntity){
                ((AbstractTurretBlockEntity) be).setRotation(payload.rotation());
            }
        });
    }
    @Override
    public void extractRenderState(@NonNull T blockEntity, @NonNull R renderState, float partialTick, @NonNull Vec3 cameraPos, ModelFeatureRenderer.@Nullable CrumblingOverlay damageOverlayState) {
        super.extractRenderState(blockEntity, renderState, partialTick, cameraPos, damageOverlayState);
        renderState.addGeckolibData(ROTATION_TICKET, blockEntity.getRotation());
        renderState.addGeckolibData(SPEED_TICKET, blockEntity.getRotationSpeed());
    }
    private static float normalizeAngle(float angle){
        angle = angle % (Math.PI_f * 2f);
        if (angle >= Math.PI_f)  angle -= Math.PI_f * 2f;
        if (angle < -Math.PI_f)  angle += Math.PI_f * 2f;
        return angle;
    }
    protected static float calcAngle(float targetAngle, float currentAngle, float speed){
        float diff = normalizeAngle(targetAngle - currentAngle);
        if (Math.abs(diff) <= speed){
            return normalizeAngle(targetAngle);
        }
        return normalizeAngle(currentAngle + Math.signum(diff) * speed);
    }
}
