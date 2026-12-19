package com.mohgworks.spellwright.client;

import com.mohgworks.spellwright.Spellwright;
import com.mohgworks.spellwright.entity.ModEntities;
import com.mohgworks.spellwright.item.ModItems;
import com.mohgworks.spellwright.item.SpellPageItem;
import com.mohgworks.spellwright.spell.Spell;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import org.jetbrains.annotations.Nullable;

/** Client registrations shared by both loaders. */
public final class ModClient {
    /** Item model predicate on spell pages: 0 for blank, (school + 1) / 10 for written pages. */
    public static final ResourceLocation SCHOOL_PROPERTY = Spellwright.id("school");

    public interface Registrar {
        <T extends Entity> void register(EntityType<? extends T> type, EntityRendererProvider<T> provider);
    }

    private ModClient() {}

    public static void registerEntityRenderers(Registrar registrar) {
        registrar.register(ModEntities.SPELL_BOLT, context -> new ThrownItemRenderer<>(context, 1.0F, true));
        registrar.register(ModEntities.SPELL_ZONE, NoopRenderer::new);
    }

    public static float pageSchool(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
        Spell spell = SpellPageItem.spell(stack);
        return spell == null ? 0.0F : (spell.school().ordinal() + 1) / 10.0F;
    }

    /** Robe tint: layer 0 is the dyed cloth, layer 1 the gold trim. */
    public static int robeColor(ItemStack stack, int tintIndex) {
        return tintIndex == 0 ? 0xFF000000 | DyedItemColor.getOrDefault(stack, ModItems.ROBE_COLOR) : -1;
    }
}
