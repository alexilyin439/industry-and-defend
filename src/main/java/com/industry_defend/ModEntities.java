package com.industry_defend;

import com.industry_defend.turrets.projectiles.TurretProjectile;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class ModEntities {
    private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Identifier.fromNamespaceAndPath(ModMain.MOD_ID, name));
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
    }
    public static final EntityType<TurretProjectile> TURRET_PROJECTILE = register(
            "turret_projectile",
            EntityType.Builder.<TurretProjectile>of(TurretProjectile::new, MobCategory.MISC)
                    .sized(0.25f, 0.25f)
    );
    public static void initialize(){}
}