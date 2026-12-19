package com.mohgworks.spellwright.effect;

import com.mohgworks.spellwright.Spellwright;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Marks (read by reactions) plus Stunned and Silenced. */
public final class ModEffects {
    public static Holder<MobEffect> SCORCHED;
    public static Holder<MobEffect> CHILLED;
    public static Holder<MobEffect> CHARGED;
    public static Holder<MobEffect> ROOTED;
    public static Holder<MobEffect> STUNNED;
    public static Holder<MobEffect> SILENCED;

    private ModEffects() {}

    public static void register() {
        SCORCHED = register("scorched", new MarkEffect(MobEffectCategory.HARMFUL, 0xE8702A));
        CHILLED = register("chilled", new MarkEffect(MobEffectCategory.HARMFUL, 0x78BEF0)
                .addAttributeModifier(Attributes.MOVEMENT_SPEED, Spellwright.id("effect.chilled"), -0.1, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        CHARGED = register("charged", new MarkEffect(MobEffectCategory.HARMFUL, 0xF0C83C));
        ROOTED = register("rooted", new MarkEffect(MobEffectCategory.HARMFUL, 0x64BE46)
                .addAttributeModifier(Attributes.MOVEMENT_SPEED, Spellwright.id("effect.rooted"), -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
                .addAttributeModifier(Attributes.JUMP_STRENGTH, Spellwright.id("effect.rooted"), -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        STUNNED = register("stunned", new MarkEffect(MobEffectCategory.HARMFUL, 0x9ED8FF)
                .addAttributeModifier(Attributes.MOVEMENT_SPEED, Spellwright.id("effect.stunned"), -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
                .addAttributeModifier(Attributes.JUMP_STRENGTH, Spellwright.id("effect.stunned"), -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
                .addAttributeModifier(Attributes.ATTACK_DAMAGE, Spellwright.id("effect.stunned"), -1.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        SILENCED = register("silenced", new MarkEffect(MobEffectCategory.BENEFICIAL, 0x1E96A0));
    }

    private static Holder<MobEffect> register(String name, MobEffect effect) {
        return Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, Spellwright.id(name), effect);
    }

    /** Plain effect; the constructor is protected in vanilla. */
    static final class MarkEffect extends MobEffect {
        MarkEffect(MobEffectCategory category, int color) {
            super(category, color);
        }
    }
}
