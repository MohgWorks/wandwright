package com.mohgworks.spellwright.entity;

import com.mohgworks.spellwright.item.ModItems;
import com.mohgworks.spellwright.spell.School;
import com.mohgworks.spellwright.spell.SpellUtil;
import com.mohgworks.spellwright.spell.Spells;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** A spell projectile: flies straight, shows its school's orb, and runs the spell's impact when it hits. */
public class SpellBolt extends ThrowableItemProjectile {
    private static final int LIFETIME = 60;

    @FunctionalInterface
    public interface Impact {
        void hit(ServerLevel level, ServerPlayer caster, SpellBolt bolt, @Nullable LivingEntity target, Vec3 pos);
    }

    private String spell = "";
    private School school = School.EMBER;

    public SpellBolt(EntityType<? extends SpellBolt> type, Level level) {
        super(type, level);
    }

    private SpellBolt(ServerPlayer caster, Level level, String spell, School school) {
        super(ModEntities.SPELL_BOLT, caster, level, new ItemStack(ModItems.ORBS.get(school)));
        this.spell = spell;
        this.school = school;
    }

    public static boolean shoot(ServerLevel level, ServerPlayer caster, String spell, School school, float speed) {
        SpellBolt bolt = new SpellBolt(caster, level, spell, school);
        bolt.shootFromRotation(caster, caster.getXRot(), caster.getYRot(), 0.0F, speed, 0.3F);
        level.addFreshEntity(bolt);
        SpellUtil.sound(level, caster.position(), school == School.EMBER ? SoundEvents.BLAZE_SHOOT.value() : SoundEvents.ILLUSIONER_CAST_SPELL, 0.6F, 1.4F);
        return true;
    }

    @Override
    protected Item getDefaultItem() {
        return ModItems.ORBS.get(School.EMBER);
    }

    @Override
    protected double getDefaultGravity() {
        return 0.0;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level() instanceof ServerLevel level) {
            level.sendParticles(school.dust(1.2F), this.getX(), this.getY(), this.getZ(), 2, 0.05, 0.05, 0.05, 0.0);
            if (this.tickCount > LIFETIME) this.discard();
        }
    }

    @Override
    protected void onHit(HitResult result) {
        if (!(this.level() instanceof ServerLevel level)) return;
        if (this.getOwner() instanceof ServerPlayer caster) {
            Impact impact = Spells.impact(spell);
            LivingEntity target = null;
            if (result instanceof EntityHitResult e && e.getEntity() instanceof LivingEntity living && SpellUtil.canHit(caster, living)) {
                target = living;
            }
            if (impact != null) impact.hit(level, caster, this, target, result.getLocation());
        }
        this.discard();
    }

    @Override
    protected boolean canHitEntity(Entity entity) {
        return super.canHitEntity(entity) && (!(this.getOwner() instanceof ServerPlayer caster) || SpellUtil.canHit(caster, entity));
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.putString("spell", spell);
        output.putString("school", school.name());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        spell = input.getStringOr("spell", "");
        try {
            school = School.valueOf(input.getStringOr("school", "EMBER"));
        } catch (IllegalArgumentException e) {
            school = School.EMBER;
        }
    }
}
