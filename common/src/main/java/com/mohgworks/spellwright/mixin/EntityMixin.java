package com.mohgworks.spellwright.mixin;

import com.mohgworks.spellwright.effect.ModEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Silenced entities don't set off sculk sensors, shriekers or wardens. */
@Mixin(Entity.class)
public abstract class EntityMixin {
    @Inject(method = "dampensVibrations", at = @At("HEAD"), cancellable = true)
    private void spellwright$silenced(CallbackInfoReturnable<Boolean> cir) {
        if ((Object) this instanceof LivingEntity living && ModEffects.SILENCED != null && living.hasEffect(ModEffects.SILENCED)) {
            cir.setReturnValue(true);
        }
    }
}
