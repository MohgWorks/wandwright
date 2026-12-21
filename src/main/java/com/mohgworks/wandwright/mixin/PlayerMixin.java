package com.mohgworks.wandwright.mixin;

import com.mohgworks.wandwright.WandwrightConfig;
import com.mohgworks.wandwright.effect.ModEffects;
import com.mohgworks.wandwright.mana.Mana;
import com.mohgworks.wandwright.mana.ManaHolder;
import com.mohgworks.wandwright.mana.SpellCooldowns;
import com.mohgworks.wandwright.net.ManaPayload;
import com.mohgworks.wandwright.net.Network;
import com.mohgworks.wandwright.spell.School;
import com.mohgworks.wandwright.spell.Spells;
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
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap;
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
    private float wandwright$mana = WandwrightConfig.get().baseMaxMana;
    @Unique
    private int wandwright$lastSent = -1;

    @Unique
    private final SpellCooldowns wandwright$cooldowns = new SpellCooldowns();
    @Unique
    private int wandwright$regenDelay;
    @Unique
    private int wandwright$recallTicks;
    @Unique
    private Vec3 wandwright$recallFrom = Vec3.ZERO;
    @Unique
    private float wandwright$recallHealth;

    protected PlayerMixin(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void wandwright$saveMana(CompoundTag tag, CallbackInfo ci) {
        tag.putFloat("wandwright_mana", wandwright$getMana());
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void wandwright$loadMana(CompoundTag tag, CallbackInfo ci) {
        if (tag.contains("wandwright_mana")) wandwright$setMana(tag.getFloat("wandwright_mana"));
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void wandwright$tick(CallbackInfo ci) {
        wandwright$cooldowns.tick();
        if (!(this.level() instanceof ServerLevel level)) return;
        Player self = (Player) (Object) this;
        if (wandwright$regenDelay > 0) wandwright$regenDelay--;
        float mana = wandwright$getMana();
        float next = Mana.tickRegen(self, mana, wandwright$regenDelay);
        if (next != mana) wandwright$setMana(next);

        if (self instanceof ServerPlayer player) {
            int whole = Math.round(wandwright$mana);
            if (whole != wandwright$lastSent || this.tickCount % 100 == 0) {
                wandwright$lastSent = whole;
                Network.toPlayer(player, new ManaPayload(wandwright$mana));
            }
            if (this.tickCount % 10 == 0 && this.hasEffect(ModEffects.SILENCED)) {
                Spells.loseTrack(level, player);
            }
            if (wandwright$recallTicks > 0) wandwright$tickRecall(level, player);
        }
    }

    @Unique
    private void wandwright$tickRecall(ServerLevel level, ServerPlayer player) {
        boolean moved = player.position().distanceToSqr(wandwright$recallFrom) > 1.0;
        boolean hurt = player.getHealth() < wandwright$recallHealth;
        if (moved || hurt) {
            wandwright$recallTicks = 0;
            player.displayClientMessage(Component.translatable("wandwright.recall.cancelled").withStyle(wwStyle -> wwStyle.withColor(0xFF6060)), true);
            return;
        }
        wandwright$recallHealth = player.getHealth();
        if (--wandwright$recallTicks > 0) {
            double angle = wandwright$recallTicks * 0.4;
            level.sendParticles(ParticleTypes.PORTAL, player.getX() + Math.cos(angle) * 0.8, player.getY() + 1.0,
                    player.getZ() + Math.sin(angle) * 0.8, 4, 0.05, 0.4, 0.05, 0.1);
            return;
        }
        // Bed or respawn anchor (without using a charge), else world spawn, like respawning.
        ServerLevel target = player.server.getLevel(player.getRespawnDimension());
        BlockPos spawn = player.getRespawnPosition();
        Vec3 home = null;
        if (target != null && spawn != null) {
            home = Player.findRespawnPositionAndUseSpawnBlock(target, spawn, player.getRespawnAngle(), player.isRespawnForced(), true).orElse(null);
        }
        if (home == null) {
            target = player.server.overworld();
            home = Vec3.atBottomCenterOf(target.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, target.getSharedSpawnPos()));
        }
        level.sendParticles(ParticleTypes.REVERSE_PORTAL, player.getX(), player.getY() + 1, player.getZ(), 40, 0.4, 0.8, 0.4, 0.05);
        player.teleportTo(target, home.x, home.y, home.z, player.getYRot(), player.getXRot());
        if (player.isAlive()) {
            ServerPlayer moved2 = player;
            moved2.resetFallDistance();
            moved2.level().playSound(null, moved2.getX(), moved2.getY(), moved2.getZ(), SoundEvents.ENDERMAN_TELEPORT,
                    net.minecraft.sounds.SoundSource.PLAYERS, 1.0F, 0.8F);
            moved2.displayClientMessage(Component.translatable("wandwright.recall.done").withStyle(wwStyle -> wwStyle.withColor(School.ENDER.color)), true);
        }
    }

    @Override
    public SpellCooldowns wandwright$cooldowns() {
        return wandwright$cooldowns;
    }

    @Override
    public float wandwright$getMana() {
        return wandwright$mana;
    }

    @Override
    public void wandwright$setMana(float mana) {
        wandwright$mana = mana;
    }

    @Override
    public void wandwright$setRegenDelay(int ticks) {
        wandwright$regenDelay = ticks;
    }

    @Override
    public int wandwright$getRecallTicks() {
        return wandwright$recallTicks;
    }

    @Override
    public void wandwright$startRecall(int ticks) {
        wandwright$recallTicks = ticks;
        wandwright$recallFrom = this.position();
        wandwright$recallHealth = this.getHealth();
    }
}
