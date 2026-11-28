package com.industry_defend.s2c;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.NonNull;

public record TurretCustomPayload(float rotation, int x, int y, int z) implements CustomPacketPayload {
    public static final Identifier ID = Identifier.fromNamespaceAndPath("mymod", "turret_sync_data");
    public static final CustomPacketPayload.Type<TurretCustomPayload> TYPE = new CustomPacketPayload.Type<>(ID);
    public static final StreamCodec<RegistryFriendlyByteBuf, TurretCustomPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, TurretCustomPayload::rotation,
            ByteBufCodecs.INT, TurretCustomPayload::x,
            ByteBufCodecs.INT, TurretCustomPayload::y,
            ByteBufCodecs.INT, TurretCustomPayload::z,
            TurretCustomPayload::new
    );
    @Override
    public @NonNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
