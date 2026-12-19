package com.mohgworks.spellwright.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mohgworks.spellwright.Spellwright;
import com.mohgworks.spellwright.item.WandItem;
import com.mohgworks.spellwright.net.CycleSpellPayload;
import java.util.function.Consumer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** "Next spell" (default V; hold sneak to go back). */
public final class Keys {
    public static final KeyMapping.Category CATEGORY = new KeyMapping.Category(Spellwright.id("controls"));
    public static final KeyMapping NEXT_SPELL = new KeyMapping("key.spellwright.next_spell",
            InputConstants.Type.KEYBOARD, InputConstants.KEY_V, CATEGORY);
    public static final KeyMapping PREVIOUS_SPELL = new KeyMapping("key.spellwright.previous_spell",
            InputConstants.Type.KEYBOARD, InputConstants.UNKNOWN.getValue(), CATEGORY);

    /** Set by the loader: sends a payload to the server. */
    public static Consumer<CustomPacketPayload> sender = payload -> {};

    private Keys() {}

    public static KeyMapping[] all() {
        return new KeyMapping[] {NEXT_SPELL, PREVIOUS_SPELL};
    }

    public static void onClientTick(Minecraft mc) {
        if (mc.player == null) return;
        while (NEXT_SPELL.consumeClick()) cycle(mc, mc.player.isShiftKeyDown() ? -1 : 1);
        while (PREVIOUS_SPELL.consumeClick()) cycle(mc, -1);
    }

    private static void cycle(Minecraft mc, int step) {
        if (mc.player.getMainHandItem().getItem() instanceof WandItem || mc.player.getOffhandItem().getItem() instanceof WandItem) {
            sender.accept(new CycleSpellPayload(step));
        }
    }
}
