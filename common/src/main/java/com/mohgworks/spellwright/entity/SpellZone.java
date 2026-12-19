package com.mohgworks.spellwright.entity;

import com.mohgworks.spellwright.spell.School;
import com.mohgworks.spellwright.spell.Spells;
import java.util.UUID;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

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
        if (this.tickCount % 10 == 0 && level.getEntity(owner) instanceof ServerPlayer caster && caster.level() == level) {
            if (school == School.FROST) Spells.blizzardPulse(level, caster, this);
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float damage) {
        return false;
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        owner = input.read("owner", UUIDUtil.CODEC).orElse(null);
        radius = input.getFloatOr("radius", 4.0F);
        duration = input.getIntOr("duration", 120);
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        if (owner != null) output.store("owner", UUIDUtil.CODEC, owner);
        output.putFloat("radius", radius);
        output.putInt("duration", duration);
    }
}
