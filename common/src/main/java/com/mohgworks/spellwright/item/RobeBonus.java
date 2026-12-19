package com.mohgworks.spellwright.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/** Extra max mana and mana regen (in percent) from a worn Mage Robe piece. */
public record RobeBonus(int mana, int regenPercent) {
    public static final Codec<RobeBonus> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.INT.fieldOf("mana").forGetter(RobeBonus::mana),
            Codec.INT.optionalFieldOf("regen_percent", 0).forGetter(RobeBonus::regenPercent)
    ).apply(i, RobeBonus::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, RobeBonus> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, RobeBonus::mana,
            ByteBufCodecs.VAR_INT, RobeBonus::regenPercent,
            RobeBonus::new);
}
