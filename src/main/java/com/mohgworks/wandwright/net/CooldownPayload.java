package com.mohgworks.wandwright.net;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/** Server to client: a spell just went on cooldown for this many ticks. */
public record CooldownPayload(ResourceLocation spell, int ticks) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeResourceLocation(spell);
        buf.writeVarInt(ticks);
    }

    public static CooldownPayload decode(FriendlyByteBuf buf) {
        return new CooldownPayload(buf.readResourceLocation(), buf.readVarInt());
    }
}
