package com.mohgworks.spellwright.client;

import com.mohgworks.spellwright.mana.ManaHolder;
import com.mohgworks.spellwright.net.ManaPayload;
import net.minecraft.client.Minecraft;

/** Applies mana updates from the server to the local player. */
public final class ClientMana {
    private ClientMana() {}

    public static void receive(ManaPayload payload) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) ((ManaHolder) mc.player).spellwright$setMana(payload.mana());
    }

    public static void receiveCooldown(com.mohgworks.spellwright.net.CooldownPayload payload) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) ((ManaHolder) mc.player).spellwright$cooldowns().set(payload.spell(), payload.ticks());
    }
}
