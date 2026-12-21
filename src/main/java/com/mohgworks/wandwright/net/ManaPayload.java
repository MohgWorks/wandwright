package com.mohgworks.wandwright.net;

import net.minecraft.network.FriendlyByteBuf;

/** Server to client: the player's current mana. Sent when the whole number changes. */
public record ManaPayload(float mana) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeFloat(mana);
    }

    public static ManaPayload decode(FriendlyByteBuf buf) {
        return new ManaPayload(buf.readFloat());
    }
}
