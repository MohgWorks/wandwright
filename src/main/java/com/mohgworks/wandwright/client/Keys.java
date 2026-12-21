package com.mohgworks.wandwright.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mohgworks.wandwright.Wandwright;
import com.mohgworks.wandwright.item.WandItem;
import com.mohgworks.wandwright.net.CycleSpellPayload;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import com.mohgworks.wandwright.net.Network;

/** "Next spell" (default V; hold sneak to go back). */
public final class Keys {
    public static final String CATEGORY = "key.categories.wandwright";
    public static final KeyMapping NEXT_SPELL = new KeyMapping("key.wandwright.next_spell",
            InputConstants.Type.KEYSYM, InputConstants.KEY_V, CATEGORY);
    public static final KeyMapping PREVIOUS_SPELL = new KeyMapping("key.wandwright.previous_spell",
            InputConstants.Type.KEYSYM, InputConstants.UNKNOWN.getValue(), CATEGORY);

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
            ClientPacketListener connection = mc.getConnection();
            if (connection != null && Network.CHANNEL.isRemotePresent(connection.getConnection())) {
                Network.CHANNEL.sendToServer(new CycleSpellPayload(step));
            }
        }
    }
}
