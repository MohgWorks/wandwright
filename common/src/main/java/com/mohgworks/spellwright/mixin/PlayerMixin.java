package com.mohgworks.spellwright.mixin;

import com.mohgworks.spellwright.SpellwrightConfig;
import com.mohgworks.spellwright.effect.ModEffects;
import com.mohgworks.spellwright.mana.Mana;
import com.mohgworks.spellwright.mana.ManaHolder;
import com.mohgworks.spellwright.mana.SpellCooldowns;
import com.mohgworks.spellwright.net.ManaPayload;
import com.mohgworks.spellwright.spell.School;
import com.mohgworks.spellwright.spell.Spells;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Mana (sent to the owning client with ManaPayload), its save data, regen, and the Recall channel. */
@Mixin(Player.class)
public abstract class PlayerMixin extends LivingEntity implements ManaHolder {
    @Unique
    private float spellwright$mana = SpellwrightConfig.get().baseMaxMana;
    @Unique
    private int spellwright$lastSent = -1;

    @Unique
    private final SpellCooldowns spellwright$cooldowns = new SpellCooldowns();
    @Unique
    private int spellwright$regenDelay;
    @Unique
    private int spellwright$recallTicks;
    @Unique
    private Vec3 spellwright$recallFrom = Vec3.ZERO;
    @Unique
    private float spellwright$recallHealth;

    protected PlayerMixin(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void spellwright$saveMana(CompoundTag tag, CallbackInfo ci) {
        tag.putFloat("spellwright_mana", spellwright$getMana());
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void spellwright$loadMana(CompoundTag tag, CallbackInfo ci) {
        if (tag.contains("spellwright_mana")) spellwright$setMana(tag.getFloat("spellwright_mana"));
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void spellwright$tick(CallbackInfo ci) {
        spellwright$cooldowns.tick();
        if (!(this.level() instanceof ServerLevel level)) return;
        Player self = (Player) (Object) this;
        if (spellwright$regenDelay > 0) spellwright$regenDelay--;
        float mana = spellwright$getMana();
        float next = Mana.tickRegen(self, mana, spellwright$regenDelay);
        if (next != mana) spellwright$setMana(next);

        if (self instanceof ServerPlayer player) {
            int whole = Math.round(spellwright$mana);
            if (whole != spellwright$lastSent || this.tickCount % 100 == 0) {
                spellwright$lastSent = whole;
                ManaPayload.sender.accept(player, new ManaPayload(spellwright$mana));
            }
            if (this.tickCount % 10 == 0 && this.hasEffect(ModEffects.SILENCED)) {
                Spells.loseTrack(level, player);
            }
            if (spellwright$recallTicks > 0) spellwright$tickRecall(level, player);
        }
    }

    @Unique
    private void spellwright$tickRecall(ServerLevel level, ServerPlayer player) {
        boolean moved = player.position().distanceToSqr(spellwright$recallFrom) > 1.0;
        boolean hurt = player.getHealth() < spellwright$recallHealth;
        if (moved || hurt) {
            spellwright$recallTicks = 0;
            player.displayClientMessage(Component.translatable("spellwright.recall.cancelled").withColor(0xFF6060), true);
            return;
        }
        spellwright$recallHealth = player.getHealth();
        if (--spellwright$recallTicks > 0) {
            double angle = spellwright$recallTicks * 0.4;
            level.sendParticles(ParticleTypes.PORTAL, player.getX() + Math.cos(angle) * 0.8, player.getY() + 1.0,
                    player.getZ() + Math.sin(angle) * 0.8, 4, 0.05, 0.4, 0.05, 0.1);
            return;
        }
        DimensionTransition home = player.findRespawnPositionAndUseSpawnBlock(false, DimensionTransition.DO_NOTHING);
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, player.getX(), player.getY() + 1, player.getZ(), 40, 0.4, 0.8, 0.4, 0.05);
        if (player.changeDimension(home) instanceof ServerPlayer moved2) {
            moved2.resetFallDistance();
            moved2.level().playSound(null, moved2.getX(), moved2.getY(), moved2.getZ(), SoundEvents.ENDERMAN_TELEPORT,
                    net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, 0.8F);
            moved2.displayClientMessage(Component.translatable("spellwright.recall.done").withColor(School.ENDER.color), true);
        }
    }

    @Override
    public SpellCooldowns spellwright$cooldowns() {
        return spellwright$cooldowns;
    }

    @Override
    public float spellwright$getMana() {
        return spellwright$mana;
    }

    @Override
    public void spellwright$setMana(float mana) {
        spellwright$mana = mana;
    }

    @Override
    public void spellwright$setRegenDelay(int ticks) {
        spellwright$regenDelay = ticks;
    }

    @Override
    public int spellwright$getRecallTicks() {
        return spellwright$recallTicks;
    }

    @Override
    public void spellwright$startRecall(int ticks) {
        spellwright$recallTicks = ticks;
        spellwright$recallFrom = this.position();
        spellwright$recallHealth = this.getHealth();
    }
}
