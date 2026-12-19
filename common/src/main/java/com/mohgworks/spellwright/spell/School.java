package com.mohgworks.spellwright.spell;

import com.mohgworks.spellwright.effect.ModEffects;
import java.util.Locale;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffect;
import org.jetbrains.annotations.Nullable;

/** The six schools. Each of the first four leaves a mark that reactions read. */
public enum School {
    EMBER(0xE8702A, () -> ModEffects.SCORCHED),
    FROST(0x78BEF0, () -> ModEffects.CHILLED),
    STORM(0xF0C83C, () -> ModEffects.CHARGED),
    VERDANT(0x64BE46, () -> ModEffects.ROOTED),
    ENDER(0xAA50DC, () -> null),
    ECHO(0x1E96A0, () -> null);

    public final int color;
    private final Supplier<@Nullable Holder<MobEffect>> mark;

    School(int color, Supplier<@Nullable Holder<MobEffect>> mark) {
        this.color = color;
        this.mark = mark;
    }

    public @Nullable Holder<MobEffect> mark() {
        return mark.get();
    }

    public String key() {
        return name().toLowerCase(Locale.ROOT);
    }

    public Component displayName() {
        return Component.translatable("spellwright.school." + key()).withColor(color);
    }

    public DustParticleOptions dust(float scale) {
        return new DustParticleOptions(new org.joml.Vector3f(((color >> 16) & 255) / 255F, ((color >> 8) & 255) / 255F, (color & 255) / 255F), scale);
    }
}
