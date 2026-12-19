package com.mohgworks.spellwright.spell;

import com.mohgworks.spellwright.SpellwrightConfig;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Targeting, damage and effect helpers shared by every spell. */
public final class SpellUtil {
    private SpellUtil() {}

    /** Can a spell from {@code caster} hurt {@code entity}? Skips allies, own pets and (if pvp is off) players. */
    public static boolean canHit(ServerPlayer caster, @Nullable Entity entity) {
        if (!(entity instanceof LivingEntity living) || !living.isAlive() || living == caster) return false;
        if (living instanceof ArmorStand) return false;
        if (living.isSpectator() || caster.isAlliedTo(living)) return false;
        if (living instanceof OwnableEntity pet && pet.getOwner() == caster) return false;
        if (living instanceof Player && !SpellwrightConfig.get().pvpSpells) return false;
        return true;
    }

    /** Friendly targets for healing spells: other players, pets, villagers and other non-hostile mobs. */
    public static boolean isFriend(ServerPlayer caster, @Nullable Entity entity) {
        if (!(entity instanceof LivingEntity living) || !living.isAlive() || living == caster) return false;
        if (living instanceof ArmorStand) return false;
        if (living instanceof net.minecraft.world.entity.monster.Enemy) return false;
        return true;
    }

    public static List<LivingEntity> enemiesAround(ServerPlayer caster, Vec3 center, double radius) {
        AABB box = new AABB(center, center).inflate(radius);
        List<LivingEntity> out = new ArrayList<>();
        for (LivingEntity e : caster.level().getEntitiesOfClass(LivingEntity.class, box, e -> canHit(caster, e))) {
            if (e.distanceToSqr(center) <= radius * radius) out.add(e);
        }
        return out;
    }

    public static DamageSource source(ServerPlayer caster, @Nullable Entity direct) {
        return caster.damageSources().indirectMagic(direct != null ? direct : caster, caster);
    }

    /**
     * Hit {@code target} with a spell of {@code school}: checks reactions, applies the school's mark
     * and deals {@code damage} (plus any reaction bonus). Damage 0 only marks or reacts.
     */
    public static void hit(ServerPlayer caster, LivingEntity target, School school, float damage, @Nullable Entity direct) {
        float bonus = Reactions.react(caster, target, school);
        float total = damage + bonus;
        if (total > 0) {
            target.hurtServer(caster.level(), source(caster, direct), total);
        }
    }

    /** What the caster is looking at within {@code range}: an entity they can hit, else a block, else a miss. */
    public static HitResult look(ServerPlayer caster, double range, boolean friendly) {
        Vec3 from = caster.getEyePosition();
        Vec3 to = from.add(caster.getLookAngle().scale(range));
        BlockHitResult block = caster.level().clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, caster));
        Vec3 end = block.getType() == HitResult.Type.MISS ? to : block.getLocation();
        AABB box = new AABB(from, end).inflate(1.0);
        EntityHitResult entity = ProjectileUtil.getEntityHitResult(caster, from, end, box,
                e -> friendly ? isFriend(caster, e) : canHit(caster, e), from.distanceToSqr(end));
        return entity != null ? entity : block;
    }

    public static void particles(ServerLevel level, ParticleOptions particle, Vec3 pos, int count, double spread, double speed) {
        level.sendParticles(particle, pos.x, pos.y, pos.z, count, spread, spread, spread, speed);
    }

    /** A line of particles, one every {@code step} blocks. */
    public static void line(ServerLevel level, ParticleOptions particle, Vec3 from, Vec3 to, double step) {
        Vec3 d = to.subtract(from);
        double len = d.length();
        if (len < 1.0E-4) return;
        Vec3 unit = d.scale(1.0 / len);
        for (double t = 0; t <= len; t += step) {
            Vec3 p = from.add(unit.scale(t));
            level.sendParticles(particle, p.x, p.y, p.z, 1, 0.02, 0.02, 0.02, 0.0);
        }
    }

    public static void sound(ServerLevel level, Vec3 pos, SoundEvent sound, float volume, float pitch) {
        level.playSound(null, pos.x, pos.y, pos.z, sound, SoundSource.PLAYERS, volume, pitch);
    }

    /** Vanilla freezing (the powder snow meter), capped a little past fully frozen. */
    public static void addFreeze(LivingEntity target, int ticks) {
        if (!target.canFreeze()) return;
        int cap = target.getTicksRequiredToFreeze() + 60;
        target.setTicksFrozen(Math.min(cap, target.getTicksFrozen() + ticks));
    }
}
