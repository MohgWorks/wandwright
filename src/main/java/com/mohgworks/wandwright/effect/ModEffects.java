package com.mohgworks.wandwright.effect;

import com.mohgworks.wandwright.Wandwright;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.registries.RegisterEvent;

/** Marks (read by reactions) plus Stunned and Silenced. Rooted and Stunned also stop jumps (see Wandwright). */
public final class ModEffects {
    public static MobEffect SCORCHED;
    public static MobEffect CHILLED;
    public static MobEffect CHARGED;
    public static MobEffect ROOTED;
    public static MobEffect STUNNED;
    public static MobEffect SILENCED;

    private ModEffects() {}

    public static void register(RegisterEvent.RegisterHelper<MobEffect> helper) {
        SCORCHED = register(helper, "scorched", new MarkEffect(MobEffectCategory.HARMFUL, 0xE8702A));
        CHILLED = register(helper, "chilled", new MarkEffect(MobEffectCategory.HARMFUL, 0x78BEF0)
                .addAttributeModifier(Attributes.MOVEMENT_SPEED, "7a1c2c11-5d0e-4c8e-9a51-1b2a3c4d5e01", -0.1, AttributeModifier.Operation.MULTIPLY_TOTAL));
        CHARGED = register(helper, "charged", new MarkEffect(MobEffectCategory.HARMFUL, 0xF0C83C));
        ROOTED = register(helper, "rooted", new MarkEffect(MobEffectCategory.HARMFUL, 0x64BE46)
                .addAttributeModifier(Attributes.MOVEMENT_SPEED, "7a1c2c11-5d0e-4c8e-9a51-1b2a3c4d5e02", -1.0, AttributeModifier.Operation.MULTIPLY_TOTAL));
        STUNNED = register(helper, "stunned", new MarkEffect(MobEffectCategory.HARMFUL, 0x9ED8FF)
                .addAttributeModifier(Attributes.MOVEMENT_SPEED, "7a1c2c11-5d0e-4c8e-9a51-1b2a3c4d5e03", -1.0, AttributeModifier.Operation.MULTIPLY_TOTAL)
                .addAttributeModifier(Attributes.ATTACK_DAMAGE, "7a1c2c11-5d0e-4c8e-9a51-1b2a3c4d5e03", -1.0, AttributeModifier.Operation.MULTIPLY_TOTAL));
        SILENCED = register(helper, "silenced", new MarkEffect(MobEffectCategory.BENEFICIAL, 0x1E96A0));
    }

    private static MobEffect register(RegisterEvent.RegisterHelper<MobEffect> helper, String name, MobEffect effect) {
        helper.register(Wandwright.id(name), effect);
        return effect;
    }

    /** Plain effect; the constructor is protected in vanilla. */
    static final class MarkEffect extends MobEffect {
        MarkEffect(MobEffectCategory category, int color) {
            super(category, color);
        }
    }
}
