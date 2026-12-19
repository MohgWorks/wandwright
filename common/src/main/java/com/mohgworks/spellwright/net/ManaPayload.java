package com.mohgworks.spellwright.net;

import com.mohgworks.spellwright.Spellwright;
import java.util.function.BiConsumer;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/** Server to client: the player's current mana. Sent when the whole number changes. */
public record ManaPayload(float mana) implements CustomPacketPayload {
    public static final Type<ManaPayload> TYPE = new Type<>(Spellwright.id("mana"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ManaPayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.FLOAT, ManaPayload::mana, ManaPayload::new);

    /** Set by the loader. Does nothing for players whose client doesn't have the mod. */
    public static BiConsumer<ServerPlayer, CustomPacketPayload> sender = (player, payload) -> {};

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
