package com.industry_defend;

import com.industry_defend.s2c.TurretCustomPayload;
import com.industry_defend.s2c.TurretProjectileCustomPayload;
import net.fabricmc.api.ModInitializer;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.world.item.CreativeModeTabs;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ModMain implements ModInitializer {
	public static final String MOD_ID = "industry-and-defend";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	@Override
	public void onInitialize() {
		PayloadTypeRegistry.clientboundPlay().register(TurretProjectileCustomPayload.TYPE, TurretProjectileCustomPayload.CODEC);
		PayloadTypeRegistry.clientboundPlay().register(TurretCustomPayload.TYPE, TurretCustomPayload.CODEC);
		ModItems.initialize();
		ModBlocks.initialize();
        ModBlockEntities.initialize();
		ModEntities.initialize();
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.INGREDIENTS).register((creativeTab) -> creativeTab.accept(ModItems.TURRET_BULLET));
		LOGGER.info("Hello Fabric world!");
	}
}