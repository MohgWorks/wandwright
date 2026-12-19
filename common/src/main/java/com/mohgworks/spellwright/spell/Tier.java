package com.mohgworks.spellwright.spell;

import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;

public enum Tier {
    NOVICE(1, 3, ChatFormatting.WHITE),
    ADEPT(2, 8, ChatFormatting.AQUA),
    MASTER(3, 15, ChatFormatting.LIGHT_PURPLE);

    public final int level;
    /** XP levels the Arcane Table charges to write a page of this tier. */
    public final int writeCost;
    public final ChatFormatting format;

    Tier(int level, int writeCost, ChatFormatting format) {
        this.level = level;
        this.writeCost = writeCost;
        this.format = format;
    }

    public Component displayName() {
        return Component.translatable("spellwright.tier." + name().toLowerCase(Locale.ROOT)).withStyle(format);
    }
}
