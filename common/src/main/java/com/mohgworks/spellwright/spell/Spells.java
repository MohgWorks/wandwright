package com.mohgworks.spellwright.spell;

import com.mohgworks.spellwright.SpellwrightConfig;
import com.mohgworks.spellwright.block.ModBlocks;
import com.mohgworks.spellwright.effect.ModEffects;
import com.mohgworks.spellwright.entity.SpellBolt;
import com.mohgworks.spellwright.entity.SpellZone;
import com.mohgworks.spellwright.mana.ManaHolder;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.BoneMealItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/** Every spell in the mod, in creative tab order. */
public final class Spells {
    private static final Map<ResourceLocation, Spell> BY_ID = new LinkedHashMap<>();
    private static final Map<String, SpellBolt.Impact> IMPACTS = new LinkedHashMap<>();

    // Ember
    public static final Spell FIREBOLT = add("firebolt", School.EMBER, Tier.NOVICE, 8, 15, () -> Items.COAL,
            (level, caster) -> SpellBolt.shoot(level, caster, "firebolt", School.EMBER, 1.7F));
    public static final Spell FLAME_DASH = add("flame_dash", School.EMBER, Tier.ADEPT, 20, 60, () -> Items.BLAZE_POWDER, Spells::flameDash);
    public static final Spell FIREBALL = add("fireball", School.EMBER, Tier.MASTER, 45, 60, () -> Items.GHAST_TEAR,
            (level, caster) -> SpellBolt.shoot(level, caster, "fireball", School.EMBER, 1.2F));
    // Frost
    public static final Spell FROST_BOLT = add("frost_bolt", School.FROST, Tier.NOVICE, 8, 15, () -> Items.SNOWBALL,
            (level, caster) -> SpellBolt.shoot(level, caster, "frost_bolt", School.FROST, 1.7F));
    public static final Spell ICE_WALL = add("ice_wall", School.FROST, Tier.ADEPT, 25, 200, () -> Items.PACKED_ICE, Spells::iceWall);
    public static final Spell BLIZZARD = add("blizzard", School.FROST, Tier.MASTER, 60, 400, () -> Items.BLUE_ICE, Spells::blizzard);
    // Storm
    public static final Spell SPARK = add("spark", School.STORM, Tier.NOVICE, 10, 20, () -> Items.COPPER_INGOT, Spells::spark);
    public static final Spell GUST = add("gust", School.STORM, Tier.ADEPT, 20, 60, () -> Items.LIGHTNING_ROD, Spells::gust);
    public static final Spell THUNDERSTRIKE = add("thunderstrike", School.STORM, Tier.MASTER, 50, 200, () -> Items.BREEZE_ROD, Spells::thunderstrike);
    // Verdant
    public static final Spell MEND = add("mend", School.VERDANT, Tier.NOVICE, 15, 100, () -> Items.BONE_MEAL, Spells::mend);
    public static final Spell ENTANGLE = add("entangle", School.VERDANT, Tier.ADEPT, 25, 80, () -> Items.GLOW_BERRIES,
            (level, caster) -> SpellBolt.shoot(level, caster, "entangle", School.VERDANT, 1.4F));
    public static final Spell OVERGROWTH = add("overgrowth", School.VERDANT, Tier.MASTER, 40, 400, () -> Items.GOLDEN_APPLE, Spells::overgrowth);
    // Ender
    public static final Spell BLINK = add("blink", School.ENDER, Tier.NOVICE, 12, 40, () -> Items.ENDER_PEARL, Spells::blink);
    public static final Spell POCKET_VOID = add("pocket_void", School.ENDER, Tier.ADEPT, 20, 40, () -> Items.ENDER_EYE, Spells::pocketVoid);
    public static final Spell RECALL = add("recall", School.ENDER, Tier.MASTER, 60, 1200, () -> Items.SHULKER_SHELL, Spells::recall);
    // Echo (loot only)
    public static final Spell ECHO_SIGHT = add("echo_sight", School.ECHO, Tier.NOVICE, 20, 600, null, Spells::echoSight);
    public static final Spell SILENCE = add("silence", School.ECHO, Tier.ADEPT, 30, 900, null, Spells::silence);
    public static final Spell SONIC_PULSE = add("sonic_pulse", School.ECHO, Tier.MASTER, 60, 300, null, Spells::sonicPulse);

    static {
        IMPACTS.put("firebolt", (level, caster, bolt, hit, pos) -> {
            if (hit != null) {
                SpellUtil.hit(caster, hit, School.EMBER, 5.0F, bolt);
                hit.igniteForSeconds(4.0F);
            }
            SpellUtil.particles(level, ParticleTypes.FLAME, pos, 12, 0.2, 0.05);
        });
        IMPACTS.put("fireball", (level, caster, bolt, hit, pos) -> {
            boolean grief = SpellwrightConfig.get().spellsBreakBlocks;
            level.explode(bolt, SpellUtil.source(caster, bolt), null, pos, 2.2F, grief,
                    grief ? Level.ExplosionInteraction.MOB : Level.ExplosionInteraction.NONE);
            for (LivingEntity e : SpellUtil.enemiesAround(caster, pos, 3.5)) {
                SpellUtil.hit(caster, e, School.EMBER, 0.0F, bolt);
                e.igniteForSeconds(3.0F);
            }
        });
        IMPACTS.put("frost_bolt", (level, caster, bolt, hit, pos) -> {
            if (hit != null) {
                SpellUtil.hit(caster, hit, School.FROST, 4.0F, bolt);
                hit.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), caster);
                SpellUtil.addFreeze(hit, 120);
            } else {
                freezeWater(level, BlockPos.containing(pos), 2);
            }
            SpellUtil.particles(level, ParticleTypes.SNOWFLAKE, pos, 14, 0.2, 0.04);
            SpellUtil.sound(level, pos, SoundEvents.PLAYER_HURT_FREEZE, 0.6F, 1.4F);
        });
        IMPACTS.put("entangle", (level, caster, bolt, hit, pos) -> {
            Collection<LivingEntity> targets = SpellUtil.enemiesAround(caster, pos, 2.5);
            if (hit != null && !targets.contains(hit)) targets.add(hit);
            for (LivingEntity e : targets) {
                SpellUtil.hit(caster, e, School.VERDANT, 1.0F, bolt);
            }
            level.sendParticles(new net.minecraft.core.particles.BlockParticleOption(ParticleTypes.BLOCK,
                    Blocks.OAK_LEAVES.defaultBlockState()), pos.x, pos.y, pos.z, 30, 1.0, 0.3, 1.0, 0.1);
            SpellUtil.sound(level, pos, SoundEvents.BONE_MEAL_USE, 1.0F, 0.7F);
        });
    }

    private Spells() {}

    private static Spell add(String name, School school, Tier tier, int mana, int cooldown, @Nullable Supplier<Item> reagent, Spell.Action action) {
        Spell spell = new Spell(name, school, tier, mana, cooldown, reagent, action);
        BY_ID.put(spell.id(), spell);
        return spell;
    }

    public static @Nullable Spell get(@Nullable ResourceLocation id) {
        return id == null ? null : BY_ID.get(id);
    }

    public static Collection<Spell> all() {
        return BY_ID.values();
    }

    public static SpellBolt.@Nullable Impact impact(String name) {
        return IMPACTS.get(name);
    }

    /** The spell whose page the Arcane Table writes from this reagent, or null. */
    public static @Nullable Spell forReagent(ItemStack stack) {
        for (Spell spell : BY_ID.values()) {
            if (spell.reagent() != null && stack.is(spell.reagent().get())) return spell;
        }
        return null;
    }

    public static boolean isDisabled(Spell spell) {
        return SpellwrightConfig.get().disabledSpells.contains(spell.id().toString());
    }

    // ----- Ember -----

    private static boolean flameDash(ServerLevel level, ServerPlayer caster) {
        Vec3 look = caster.getLookAngle();
        Vec3 dir = new Vec3(look.x, Math.max(0.05, look.y * 0.4), look.z).normalize();
        Vec3 from = caster.position();
        Vec3 to = from.add(dir.scale(6.0));
        caster.setDeltaMovement(dir.scale(1.7));
        caster.hurtMarked = true;
        caster.resetFallDistance();
        Set<LivingEntity> burned = new HashSet<>();
        for (int i = 0; i <= 12; i++) {
            Vec3 p = from.add(to.subtract(from).scale(i / 12.0));
            level.sendParticles(ParticleTypes.FLAME, p.x, p.y + 0.2, p.z, 3, 0.2, 0.1, 0.2, 0.01);
            burned.addAll(SpellUtil.enemiesAround(caster, p.add(0, 0.9, 0), 1.6));
        }
        for (LivingEntity e : burned) {
            SpellUtil.hit(caster, e, School.EMBER, 4.0F, null);
            e.igniteForSeconds(3.0F);
        }
        SpellUtil.sound(level, from, SoundEvents.FIRECHARGE_USE, 0.8F, 1.3F);
        return true;
    }

    // ----- Frost -----

    static void freezeWater(ServerLevel level, BlockPos center, int radius) {
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-radius, -radius, -radius), center.offset(radius, radius, radius))) {
            BlockState state = level.getBlockState(p);
            if (state.getFluidState().is(Fluids.WATER) && state.getFluidState().isSource() && state.is(Blocks.WATER)
                    && level.getBlockState(p.above()).isAir() && p.distSqr(center) <= radius * radius + 1) {
                // Frosted ice (like Frost Walker) melts back into water by itself.
                level.setBlockAndUpdate(p, Blocks.FROSTED_ICE.defaultBlockState());
                level.scheduleTick(p.immutable(), Blocks.FROSTED_ICE, 60 + level.random.nextInt(60));
            }
        }
    }

    private static boolean iceWall(ServerLevel level, ServerPlayer caster) {
        Direction facing = caster.getDirection();
        Direction side = facing.getClockWise();
        BlockPos base = caster.blockPosition().relative(facing, 3);
        // Settle the wall on the ground in front of the caster.
        for (int i = 0; i < 3 && level.getBlockState(base.below()).canBeReplaced(); i++) base = base.below();
        for (int i = 0; i < 3 && !level.getBlockState(base).canBeReplaced(); i++) base = base.above();
        int placed = 0;
        for (int w = -2; w <= 2; w++) {
            for (int h = 0; h < 3; h++) {
                BlockPos p = base.relative(side, w).above(h);
                BlockState state = level.getBlockState(p);
                if (state.canBeReplaced() && state.getFluidState().isEmpty() && level.getEntities((Entity) null, new AABB(p)).isEmpty()) {
                    level.setBlockAndUpdate(p, ModBlocks.CONJURED_ICE.defaultBlockState());
                    level.scheduleTick(p, ModBlocks.CONJURED_ICE, 200 + level.getRandom().nextInt(20));
                    placed++;
                }
            }
        }
        if (placed == 0) return false;
        SpellUtil.sound(level, Vec3.atCenterOf(base), SoundEvents.AMETHYST_BLOCK_RESONATE, 1.0F, 0.6F);
        SpellUtil.particles(level, ParticleTypes.SNOWFLAKE, Vec3.atCenterOf(base.above()), 30, 1.2, 0.02);
        return true;
    }

    private static boolean blizzard(ServerLevel level, ServerPlayer caster) {
        HitResult hit = SpellUtil.look(caster, 24.0, false);
        Vec3 at = hit.getType() == HitResult.Type.MISS
                ? caster.getEyePosition().add(caster.getLookAngle().scale(24.0)) : hit.getLocation();
        if (hit instanceof EntityHitResult e) at = e.getEntity().position();
        SpellZone.spawn(level, caster, at, School.FROST, 4.5F, 120);
        SpellUtil.sound(level, at, SoundEvents.PLAYER_HURT_FREEZE, 1.5F, 0.6F);
        return true;
    }

    /** Called by the blizzard zone every 10 ticks. */
    public static void blizzardPulse(ServerLevel level, ServerPlayer caster, SpellZone zone) {
        for (LivingEntity e : SpellUtil.enemiesAround(caster, zone.position().add(0, 1, 0), zone.radius())) {
            SpellUtil.hit(caster, e, School.FROST, 1.5F, zone);
            e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 2), caster);
            SpellUtil.addFreeze(e, 40);
        }
    }

    // ----- Storm -----

    private static boolean spark(ServerLevel level, ServerPlayer caster) {
        Vec3 from = caster.getEyePosition().add(0, -0.2, 0);
        if (!(SpellUtil.look(caster, 16.0, false) instanceof EntityHitResult first) || !(first.getEntity() instanceof LivingEntity target)) {
            HitResult miss = SpellUtil.look(caster, 16.0, false);
            SpellUtil.line(level, ParticleTypes.ELECTRIC_SPARK, from, miss.getLocation(), 0.3);
            return false;
        }
        List<LivingEntity> chain = new ArrayList<>();
        chain.add(target);
        LivingEntity current = target;
        for (int i = 0; i < 2; i++) {
            LivingEntity next = null;
            double best = Double.MAX_VALUE;
            for (LivingEntity e : SpellUtil.enemiesAround(caster, current.position(), 5.0)) {
                if (chain.contains(e)) continue;
                double d = e.distanceToSqr(current);
                if (d < best) {
                    best = d;
                    next = e;
                }
            }
            if (next == null) break;
            chain.add(next);
            current = next;
        }
        Vec3 prev = from;
        for (int i = 0; i < chain.size(); i++) {
            LivingEntity e = chain.get(i);
            Vec3 mid = e.position().add(0, e.getBbHeight() * 0.5, 0);
            SpellUtil.line(level, ParticleTypes.ELECTRIC_SPARK, prev, mid, 0.25);
            SpellUtil.hit(caster, e, School.STORM, i == 0 ? 4.0F : 3.0F, null);
            prev = mid;
        }
        SpellUtil.sound(level, target.position(), SoundEvents.TRIDENT_THUNDER.value(), 0.35F, 1.8F);
        return true;
    }

    private static boolean gust(ServerLevel level, ServerPlayer caster) {
        Vec3 look = caster.getLookAngle();
        if (caster.getXRot() > 60.0F) {
            Vec3 v = caster.getDeltaMovement();
            caster.setDeltaMovement(v.x, 1.25, v.z);
            caster.hurtMarked = true;
            caster.resetFallDistance();
            caster.addEffect(new MobEffectInstance(MobEffects.SLOW_FALLING, 30, 0, false, false, true));
            SpellUtil.particles(level, ParticleTypes.GUST_EMITTER_SMALL, caster.position(), 1, 0, 0);
        } else {
            Vec3 eye = caster.getEyePosition();
            for (LivingEntity e : SpellUtil.enemiesAround(caster, eye, 7.0)) {
                Vec3 to = e.position().add(0, e.getBbHeight() * 0.5, 0).subtract(eye);
                if (to.normalize().dot(look) < 0.5) continue;
                e.push(look.x * 2.0, 0.45, look.z * 2.0);
                e.hurtMarked = true;
                SpellUtil.hit(caster, e, School.STORM, 1.0F, null);
            }
            for (int i = 1; i <= 5; i++) {
                Vec3 p = eye.add(look.scale(i * 1.2));
                level.sendParticles(ParticleTypes.GUST, p.x, p.y, p.z, 1, 0.1, 0.1, 0.1, 0);
            }
        }
        SpellUtil.sound(level, caster.position(), SoundEvents.WIND_CHARGE_BURST.value(), 0.9F, 1.0F);
        return true;
    }

    private static boolean thunderstrike(ServerLevel level, ServerPlayer caster) {
        HitResult hit = SpellUtil.look(caster, 32.0, false);
        if (hit.getType() == HitResult.Type.MISS) return false;
        Vec3 at = hit instanceof EntityHitResult e ? e.getEntity().position() : hit.getLocation();
        LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level);
        if (bolt == null) return false;
        bolt.moveTo(at.x, at.y, at.z);
        bolt.setVisualOnly(true);
        bolt.setCause(caster);
        level.addFreshEntity(bolt);
        for (LivingEntity e : SpellUtil.enemiesAround(caster, at, 2.5)) {
            SpellUtil.hit(caster, e, School.STORM, 8.0F, null);
        }
        if (SpellwrightConfig.get().spellsBreakBlocks && hit instanceof BlockHitResult block) {
            BlockPos firePos = block.getBlockPos().relative(block.getDirection());
            if (level.getBlockState(firePos).isAir()) level.setBlockAndUpdate(firePos, BaseFireBlock.getState(level, firePos));
        }
        return true;
    }

    // ----- Verdant -----

    private static boolean mend(ServerLevel level, ServerPlayer caster) {
        LivingEntity target = caster;
        if (SpellUtil.look(caster, 8.0, true) instanceof EntityHitResult e && e.getEntity() instanceof LivingEntity friend) {
            target = friend;
        }
        target.heal(4.0F);
        target.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 80, 0), caster);
        SpellUtil.particles(level, ParticleTypes.HAPPY_VILLAGER, target.position().add(0, target.getBbHeight() * 0.6, 0), 15, 0.4, 0.0);
        SpellUtil.sound(level, target.position(), SoundEvents.AMETHYST_BLOCK_CHIME, 1.0F, 1.2F);
        return true;
    }

    private static boolean overgrowth(ServerLevel level, ServerPlayer caster) {
        BlockPos center = caster.blockPosition();
        ItemStack meal = new ItemStack(Items.BONE_MEAL, 64);
        for (BlockPos p : BlockPos.betweenClosed(center.offset(-3, -2, -3), center.offset(3, 2, 3))) {
            if (level.getRandom().nextFloat() < 0.6F && BoneMealItem.growCrop(meal, level, p)) {
                level.levelEvent(LevelEvent.PARTICLES_AND_SOUND_PLANT_GROWTH, p, 15);
            }
        }
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, caster.getBoundingBox().inflate(6.0),
                e -> e == caster || SpellUtil.isFriend(caster, e))) {
            e.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 100, 1), caster);
        }
        SpellUtil.particles(level, ParticleTypes.HAPPY_VILLAGER, caster.position().add(0, 1, 0), 40, 3.0, 0.0);
        return true;
    }

    // ----- Ender -----

    private static boolean blink(ServerLevel level, ServerPlayer caster) {
        Vec3 from = caster.position();
        Vec3 look = caster.getLookAngle();
        Vec3 eye = caster.getEyePosition();
        BlockHitResult hit = level.clip(new net.minecraft.world.level.ClipContext(eye, eye.add(look.scale(8.0)),
                net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, caster));
        double dist = hit.getType() == HitResult.Type.MISS ? 8.0 : Math.max(0.0, hit.getLocation().distanceTo(eye) - 0.6);
        Vec3 target = null;
        for (double d = dist; d >= 1.0 && target == null; d -= 0.5) {
            Vec3 feet = eye.add(look.scale(d)).subtract(0, caster.getEyeHeight(), 0);
            for (double up = 0; up <= 1.5; up += 0.5) {
                Vec3 p = feet.add(0, up, 0);
                if (level.noCollision(caster, caster.getBoundingBox().move(p.subtract(from)))) {
                    target = p;
                    break;
                }
            }
        }
        if (target == null) return false;
        SpellUtil.particles(level, ParticleTypes.PORTAL, from.add(0, 1, 0), 30, 0.3, 0.5);
        caster.teleportTo(target.x, target.y, target.z);
        caster.resetFallDistance();
        SpellUtil.particles(level, ParticleTypes.REVERSE_PORTAL, target.add(0, 1, 0), 30, 0.3, 0.05);
        SpellUtil.sound(level, target, SoundEvents.ENDERMAN_TELEPORT, 0.8F, 1.2F);
        return true;
    }

    private static boolean pocketVoid(ServerLevel level, ServerPlayer caster) {
        caster.openMenu(new SimpleMenuProvider((id, inventory, player) -> ChestMenu.threeRows(id, inventory, player.getEnderChestInventory()),
                Component.translatable("container.enderchest")));
        SpellUtil.sound(level, caster.position(), SoundEvents.ENDER_CHEST_OPEN, 0.7F, 1.2F);
        return true;
    }

    private static boolean recall(ServerLevel level, ServerPlayer caster) {
        ManaHolder holder = (ManaHolder) caster;
        if (holder.spellwright$getRecallTicks() > 0) return false;
        holder.spellwright$startRecall(100);
        caster.displayClientMessage(Component.translatable("spellwright.recall.start").withColor(School.ENDER.color), true);
        SpellUtil.sound(level, caster.position(), SoundEvents.PORTAL_TRIGGER, 0.4F, 1.4F);
        return true;
    }

    // ----- Echo -----

    private static boolean echoSight(ServerLevel level, ServerPlayer caster) {
        int n = 0;
        for (LivingEntity e : level.getEntitiesOfClass(LivingEntity.class, caster.getBoundingBox().inflate(32.0), e -> e != caster)) {
            e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 300, 0, false, false), caster);
            n++;
        }
        SpellUtil.particles(level, ParticleTypes.SCULK_SOUL, caster.position().add(0, 1, 0), 20, 0.6, 0.05);
        SpellUtil.sound(level, caster.position(), SoundEvents.SCULK_CLICKING, 1.0F, 0.8F);
        Reactions.award(caster, "echo", "done");
        return true;
    }

    private static boolean silence(ServerLevel level, ServerPlayer caster) {
        caster.addEffect(new MobEffectInstance(ModEffects.SILENCED, 160, 0, false, true, true));
        loseTrack(level, caster);
        SpellUtil.particles(level, ParticleTypes.SCULK_SOUL, caster.position().add(0, 1, 0), 20, 0.6, 0.02);
        SpellUtil.sound(level, caster.position(), SoundEvents.SCULK_CLICKING, 0.6F, 0.5F);
        Reactions.award(caster, "echo", "done");
        return true;
    }

    /** Mobs near a Silenced player forget about them. Called on cast and every 10 ticks while Silenced. */
    public static void loseTrack(ServerLevel level, ServerPlayer player) {
        for (Mob mob : level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(24.0), m -> m.getTarget() == player)) {
            mob.setTarget(null);
        }
    }

    private static boolean sonicPulse(ServerLevel level, ServerPlayer caster) {
        Vec3 eye = caster.getEyePosition();
        Vec3 look = caster.getLookAngle();
        BlockHitResult wall = level.clip(new net.minecraft.world.level.ClipContext(eye, eye.add(look.scale(20.0)),
                net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, caster));
        double len = wall.getType() == HitResult.Type.MISS ? 20.0 : wall.getLocation().distanceTo(eye);
        Set<LivingEntity> hit = new HashSet<>();
        for (double d = 1.0; d <= len; d += 1.0) {
            Vec3 p = eye.add(look.scale(d));
            level.sendParticles(ParticleTypes.SONIC_BOOM, p.x, p.y, p.z, 1, 0, 0, 0, 0);
            hit.addAll(SpellUtil.enemiesAround(caster, p.subtract(0, 0.6, 0), 1.3));
        }
        for (LivingEntity e : hit) {
            e.hurt(caster.damageSources().sonicBoom(caster), 10.0F);
        }
        SpellUtil.sound(level, caster.position(), SoundEvents.WARDEN_SONIC_BOOM, 1.0F, 1.2F);
        Reactions.award(caster, "echo", "done");
        return true;
    }
}
