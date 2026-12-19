package com.mohgworks.spellwright.entity;

import com.mohgworks.spellwright.Spellwright;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class ModEntities {
    public static EntityType<SpellBolt> SPELL_BOLT;
    public static EntityType<SpellZone> SPELL_ZONE;

    private ModEntities() {}

    public static void register() {
        SPELL_BOLT = register("spell_bolt", EntityType.Builder.<SpellBolt>of(SpellBolt::new, MobCategory.MISC)
                .noLootTable().sized(0.3F, 0.3F).clientTrackingRange(6).updateInterval(5));
        SPELL_ZONE = register("spell_zone", EntityType.Builder.<SpellZone>of(SpellZone::new, MobCategory.MISC)
                .noLootTable().sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20).fireImmune());
    }

    private static <T extends Entity> EntityType<T> register(String name, EntityType.Builder<T> builder) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, Spellwright.id(name));
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.build(key));
    }
}
