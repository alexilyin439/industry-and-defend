package com.industry_defend.s2c;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public record TurretProjectileCustomPayload(float angleG, float angleV, int  entityId) implements CustomPacketPayload {
    private static final Identifier ID = Identifier.fromNamespaceAndPath("example-mod", "turret_projectile_sync_data");
    public static final CustomPacketPayload.Type<TurretProjectileCustomPayload> TYPE = new CustomPacketPayload.Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, TurretProjectileCustomPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, TurretProjectileCustomPayload::angleG,
            ByteBufCodecs.FLOAT, TurretProjectileCustomPayload::angleV,
            ByteBufCodecs.INT, TurretProjectileCustomPayload::entityId,
            TurretProjectileCustomPayload::new
    );
    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
