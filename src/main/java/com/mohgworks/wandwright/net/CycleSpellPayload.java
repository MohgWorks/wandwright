package com.mohgworks.wandwright.net;

import com.mohgworks.wandwright.item.WandItem;
import com.mohgworks.wandwright.item.WandSpells;
import com.mohgworks.wandwright.spell.Spell;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;

/** Client to server: select the next (+1) or previous (-1) spell on the held wand. */
public record CycleSpellPayload(int step) {
    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(step);
    }

    public static CycleSpellPayload decode(FriendlyByteBuf buf) {
        return new CycleSpellPayload(buf.readVarInt());
    }

    /** Runs on the server thread. */
    public static void handle(ServerPlayer player, CycleSpellPayload payload) {
        for (InteractionHand hand : InteractionHand.values()) {
            ItemStack stack = player.getItemInHand(hand);
            if (!(stack.getItem() instanceof WandItem wand)) continue;
            WandSpells spells = WandItem.spells(stack);
            if (spells.spells().size() < 2) return;
            WandSpells next = spells.cycle(payload.step() >= 0 ? 1 : -1);
            WandItem.setSpells(stack, next);
            Spell spell = next.selectedSpell();
            if (spell != null) {
                player.displayClientMessage(spell.displayName().copy().withStyle(wwStyle -> wwStyle.withColor(spell.school().color))
                        .append(Component.literal("  " + wand.cost(spell) + " ").withStyle(wwStyle -> wwStyle.withColor(0xB070F0)))
                        .append(Component.translatable("wandwright.mana").withStyle(wwStyle -> wwStyle.withColor(0xB070F0))), true);
            }
            return;
        }
    }
}
