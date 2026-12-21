package com.mohgworks.wandwright.client;

import com.mohgworks.wandwright.mana.ManaHolder;
import com.mohgworks.wandwright.net.ManaPayload;
import net.minecraft.client.Minecraft;

/** Applies mana updates from the server to the local player. */
public final class ClientMana {
    private ClientMana() {}

    public static void receive(ManaPayload payload) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) ((ManaHolder) mc.player).wandwright$setMana(payload.mana());
    }

    public static void receiveCooldown(com.mohgworks.wandwright.net.CooldownPayload payload) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) ((ManaHolder) mc.player).wandwright$cooldowns().set(payload.spell(), payload.ticks());
    }
}
