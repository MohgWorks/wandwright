package com.mohgworks.wandwright.net;

import com.mohgworks.wandwright.Wandwright;
import com.mohgworks.wandwright.client.ClientMana;
import java.util.function.Supplier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/**
 * One Forge channel for the three packets. The mod is optional on the other side: a vanilla client
 * gets no mana packets, and the client only sends spell switches to servers that have the mod.
 */
public final class Network {
    private static final String VERSION = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(Wandwright.id("main"),
            () -> VERSION, remote -> VERSION.equals(remote) || NetworkRegistry.ABSENT.version().equals(remote) || NetworkRegistry.ACCEPTVANILLA.equals(remote),
            remote -> VERSION.equals(remote) || NetworkRegistry.ABSENT.version().equals(remote) || NetworkRegistry.ACCEPTVANILLA.equals(remote));

    private Network() {}

    public static void register() {
        CHANNEL.messageBuilder(CycleSpellPayload.class, 0, NetworkDirection.PLAY_TO_SERVER)
                .encoder(CycleSpellPayload::encode).decoder(CycleSpellPayload::decode)
                .consumerMainThread((CycleSpellPayload payload, Supplier<NetworkEvent.Context> context) -> {
                    ServerPlayer player = context.get().getSender();
                    if (player != null) CycleSpellPayload.handle(player, payload);
                }).add();
        // The client handlers only run on the client; ClientMana is never touched on a dedicated server.
        CHANNEL.messageBuilder(ManaPayload.class, 1, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(ManaPayload::encode).decoder(ManaPayload::decode)
                .consumerMainThread((ManaPayload payload, Supplier<NetworkEvent.Context> context) -> ClientMana.receive(payload)).add();
        CHANNEL.messageBuilder(CooldownPayload.class, 2, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(CooldownPayload::encode).decoder(CooldownPayload::decode)
                .consumerMainThread((CooldownPayload payload, Supplier<NetworkEvent.Context> context) -> ClientMana.receiveCooldown(payload)).add();
    }

    public static void toPlayer(ServerPlayer player, Object payload) {
        if (CHANNEL.isRemotePresent(player.connection.connection)) {
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), payload);
        }
    }

}
