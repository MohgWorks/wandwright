package com.mohgworks.spellwright.client;

import com.mohgworks.spellwright.entity.ModEntities;
import com.mohgworks.spellwright.entity.SpellBolt;
import com.mohgworks.spellwright.entity.SpellZone;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

/** Client registrations shared by both loaders. */
public final class ModClient {
    public interface Registrar<T> {
        void register(Identifier id, T value);
    }

    private ModClient() {}

    public static void registerEntityRenderers(Registrar<EntityRendererProvider<?>> registrar) {
        EntityRendererProvider<SpellBolt> bolt = context -> new ThrownItemRenderer<>(context, 1.0F, true);
        registrar.register(BuiltInRegistries.ENTITY_TYPE.getKey(ModEntities.SPELL_BOLT), bolt);
        EntityRendererProvider<SpellZone> zone = NoopRenderer::new;
        registrar.register(BuiltInRegistries.ENTITY_TYPE.getKey(ModEntities.SPELL_ZONE), zone);
    }
}
