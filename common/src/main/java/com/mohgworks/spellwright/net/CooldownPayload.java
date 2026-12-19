package com.mohgworks.spellwright.net;

import com.mohgworks.spellwright.Spellwright;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/** Server to client: a spell just went on cooldown for this many ticks. */
public record CooldownPayload(ResourceLocation spell, int ticks) implements CustomPacketPayload {
    public static final Type<CooldownPayload> TYPE = new Type<>(Spellwright.id("cooldown"));
    public static final StreamCodec<RegistryFriendlyByteBuf, CooldownPayload> CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC, CooldownPayload::spell,
            ByteBufCodecs.VAR_INT, CooldownPayload::ticks,
            CooldownPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
