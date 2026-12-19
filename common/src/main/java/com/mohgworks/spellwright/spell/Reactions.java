package com.mohgworks.spellwright.spell;

import com.mohgworks.spellwright.Spellwright;
import com.mohgworks.spellwright.effect.ModEffects;
import java.util.Locale;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Elemental reactions: a spell hitting a target that already carries another school's mark. */
public final class Reactions {
    public static final int MARK_TICKS = 100;
    public static final int ROOT_TICKS = 60;

    public enum Reaction {
        THERMAL_SHOCK(0xFF8A3D), STEAM_BURST(0xE8F0F8), SHATTER(0x9ED8FF), WILDFIRE(0xFF5A1F), CONDUCT(0xFFE55C);

        public final int color;

        Reaction(int color) {
            this.color = color;
        }

        public String key() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    private Reactions() {}

    /** Runs the reaction (if any) and returns its bonus damage; otherwise applies the school's mark and returns 0. */
    public static float react(ServerPlayer caster, LivingEntity target, School school) {
        ServerLevel level = caster.level();
        Vec3 pos = target.position().add(0, target.getBbHeight() * 0.5, 0);

        if (school == School.EMBER && target.hasEffect(ModEffects.CHILLED)) {
            target.removeEffect(ModEffects.CHILLED);
            SpellUtil.particles(level, ParticleTypes.FLAME, pos, 25, 0.4, 0.08);
            SpellUtil.particles(level, ParticleTypes.SNOWFLAKE, pos, 15, 0.4, 0.05);
            SpellUtil.sound(level, pos, SoundEvents.FIRE_EXTINGUISH, 1.0F, 0.7F);
            announce(caster, Reaction.THERMAL_SHOCK);
            return 6.0F;
        }
        if (school == School.FROST && target.hasEffect(ModEffects.SCORCHED)) {
            target.removeEffect(ModEffects.SCORCHED);
            SpellUtil.particles(level, ParticleTypes.CLOUD, pos, 40, 1.0, 0.1);
            SpellUtil.sound(level, pos, SoundEvents.FIRE_EXTINGUISH, 1.2F, 1.4F);
            for (LivingEntity near : SpellUtil.enemiesAround(caster, pos, 3.0)) {
                Vec3 push = near.position().subtract(target.position()).multiply(1, 0, 1);
                push = push.lengthSqr() < 1.0E-4 ? caster.getLookAngle().multiply(1, 0, 1) : push.normalize();
                near.push(push.x * 0.9, 0.35, push.z * 0.9);
                near.needsSync = true;
                near.syncVelocity = true;
                near.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, 40), caster);
            }
            announce(caster, Reaction.STEAM_BURST);
            return 2.0F;
        }
        if (school == School.STORM && target.hasEffect(ModEffects.CHILLED)) {
            target.removeEffect(ModEffects.CHILLED);
            boolean frozen = target.isFullyFrozen();
            target.addEffect(new MobEffectInstance(ModEffects.STUNNED, 30), caster);
            level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK,
                    net.minecraft.world.level.block.Blocks.ICE.defaultBlockState()), pos.x, pos.y, pos.z, 30, 0.4, 0.5, 0.4, 0.2);
            SpellUtil.sound(level, pos, SoundEvents.ICE_BALL_BREAK, 1.0F, 0.8F);
            announce(caster, Reaction.SHATTER);
            return frozen ? 8.0F : 4.0F;
        }
        if (school == School.EMBER && target.hasEffect(ModEffects.ROOTED)) {
            target.removeEffect(ModEffects.ROOTED);
            for (LivingEntity near : SpellUtil.enemiesAround(caster, pos, 3.0)) {
                near.igniteForSeconds(5.0F);
                near.addEffect(new MobEffectInstance(ModEffects.SCORCHED, MARK_TICKS), caster);
                SpellUtil.line(level, ParticleTypes.FLAME, pos, near.position().add(0, near.getBbHeight() * 0.5, 0), 0.3);
            }
            target.igniteForSeconds(5.0F);
            SpellUtil.sound(level, pos, SoundEvents.FIRECHARGE_USE, 1.0F, 0.8F);
            announce(caster, Reaction.WILDFIRE);
            return 2.0F;
        }
        if (school == School.STORM && target.hasEffect(ModEffects.CHARGED) && target.isInWaterOrRain()) {
            target.removeEffect(ModEffects.CHARGED);
            for (LivingEntity near : SpellUtil.enemiesAround(caster, pos, 6.0)) {
                if (near == target || !near.isInWaterOrRain()) continue;
                SpellUtil.line(level, ParticleTypes.ELECTRIC_SPARK, pos, near.position().add(0, near.getBbHeight() * 0.5, 0), 0.25);
                near.hurtServer(level, SpellUtil.source(caster, null), 4.0F);
            }
            SpellUtil.sound(level, pos, SoundEvents.TRIDENT_THUNDER.value(), 0.6F, 1.6F);
            announce(caster, Reaction.CONDUCT);
            return 2.0F;
        }

        Holder<MobEffect> mark = school.mark();
        if (mark != null) {
            int ticks = mark == ModEffects.ROOTED ? ROOT_TICKS : MARK_TICKS;
            target.addEffect(new MobEffectInstance(mark, ticks, 0, false, true, true), caster);
        }
        return 0.0F;
    }

    private static void announce(ServerPlayer caster, Reaction reaction) {
        caster.sendOverlayMessage(Component.translatable("spellwright.reaction." + reaction.key()).withColor(reaction.color));
        award(caster, "reaction/" + reaction.key(), "done");
        award(caster, "chemist", reaction.key());
    }

    /** Grants one criterion of one of our advancements (all of them use code-only "impossible" criteria). */
    public static void award(ServerPlayer player, String advancement, String criterion) {
        AdvancementHolder holder = player.level().getServer().getAdvancements().get(Spellwright.id(advancement));
        if (holder != null) {
            player.getAdvancements().award(holder, criterion);
        }
    }
}
