package com.industry_defend.client;

import com.industry_defend.ModBlockEntities;
import com.industry_defend.ModEntities;
import com.industry_defend.s2c.TurretCustomPayload;
import com.industry_defend.s2c.TurretProjectileCustomPayload;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderers;
import net.minecraft.client.renderer.entity.EntityRenderers;

public class ModClientMain implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        BlockEntityRenderers.register(ModBlockEntities.TURRET_BLOCK_ENTITY, TurretBlockEntityRenderer::new);
        BlockEntityRenderers.register(ModBlockEntities.MECHANICAL_DRILL_CONTROLLER_BE, MechanicalDrillBERenderer::new);
        EntityRenderers.register(ModEntities.TURRET_PROJECTILE, TurretProjectileRenderer::new);
        ClientPlayNetworking.registerGlobalReceiver(TurretCustomPayload.TYPE, AbstractTurretBERenderer::handle);
        ClientPlayNetworking.registerGlobalReceiver(TurretProjectileCustomPayload.TYPE, TurretProjectileRenderer::handle);
    }
}