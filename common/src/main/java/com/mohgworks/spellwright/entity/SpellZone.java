package com.mohgworks.spellwright.entity;

import com.mohgworks.spellwright.spell.School;
import com.mohgworks.spellwright.spell.Spells;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** An invisible area spell (Blizzard). Server-side only logic; clients only see its particles. */
public class SpellZone extends Entity {
    private @Nullable UUID owner;
    private School school = School.FROST;
    private float radius = 4.0F;
    private int duration = 120;

    public SpellZone(EntityType<? extends SpellZone> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public static void spawn(ServerLevel level, ServerPlayer caster, Vec3 at, School school, float radius, int duration) {
        SpellZone zone = new SpellZone(ModEntities.SPELL_ZONE, level);
        zone.setPos(at);
        zone.owner = caster.getUUID();
        zone.school = school;
        zone.radius = radius;
        zone.duration = duration;
        level.addFreshEntity(zone);
    }

    public float radius() {
        return radius;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.tickCount > duration || owner == null) {
            this.discard();
            return;
        }
        for (int i = 0; i < 6; i++) {
            double a = this.random.nextDouble() * Math.PI * 2;
            double r = Math.sqrt(this.random.nextDouble()) * radius;
            double x = this.getX() + Math.cos(a) * r;
            double z = this.getZ() + Math.sin(a) * r;
            double y = this.getY() + 0.2 + this.random.nextDouble() * 3.0;
            level.sendParticles(ParticleTypes.SNOWFLAKE, x, y, z, 1, 0, -0.05, 0, 0.02);
        }
        if (this.tickCount % 10 == 0 && level.getEntity(owner) instanceof ServerPlayer caster && caster.serverLevel() == level) {
            if (school == School.FROST) Spells.blizzardPulse(level, caster, this);
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public boolean hurt(DamageSource source, float damage) {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        owner = tag.hasUUID("owner") ? tag.getUUID("owner") : null;
        radius = tag.contains("radius") ? tag.getFloat("radius") : 4.0F;
        duration = tag.contains("duration") ? tag.getInt("duration") : 120;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        if (owner != null) tag.putUUID("owner", owner);
        tag.putFloat("radius", radius);
        tag.putInt("duration", duration);
    }
}
