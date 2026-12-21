package com.mohgworks.wandwright.entity;

import com.mohgworks.wandwright.Wandwright;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraftforge.registries.RegisterEvent;

public final class ModEntities {
    public static EntityType<SpellBolt> SPELL_BOLT;
    public static EntityType<SpellZone> SPELL_ZONE;

    private ModEntities() {}

    public static void register(RegisterEvent.RegisterHelper<EntityType<?>> helper) {
        SPELL_BOLT = register(helper, "spell_bolt", EntityType.Builder.<SpellBolt>of(SpellBolt::new, MobCategory.MISC)
                .sized(0.3F, 0.3F).clientTrackingRange(6).updateInterval(5));
        SPELL_ZONE = register(helper, "spell_zone", EntityType.Builder.<SpellZone>of(SpellZone::new, MobCategory.MISC)
                .sized(0.5F, 0.5F).clientTrackingRange(4).updateInterval(20).fireImmune());
    }

    private static <T extends Entity> EntityType<T> register(RegisterEvent.RegisterHelper<EntityType<?>> helper, String name,
                                                             EntityType.Builder<T> builder) {
        EntityType<T> type = builder.build(Wandwright.id(name).toString());
        helper.register(Wandwright.id(name), type);
        return type;
    }
}
