package com.mohgworks.spellwright.client;

import com.mohgworks.spellwright.Spellwright;
import com.mohgworks.spellwright.SpellwrightConfig;
import com.mohgworks.spellwright.item.WandItem;
import com.mohgworks.spellwright.mana.Mana;
import com.mohgworks.spellwright.spell.Spell;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Mana crystals to the right of the hotbar, plus the selected spell while a wand is held. */
public final class ManaHud {
    private static final Identifier CRYSTALS = Spellwright.id("textures/gui/mana.png");
    private static final int PER_CRYSTAL = 10;
    private static final int PER_ROW = 10;

    private ManaHud() {}

    public static void extract(GuiGraphicsExtractor g) {
        Minecraft mc = Minecraft.getInstance();
        Player player = mc.player;
        if (player == null || player.isSpectator() || mc.getDebugOverlay().showDebugScreen()) return;
        try {
            draw(g, mc, player);
        } catch (RuntimeException e) {
            // Never take the HUD down with us.
        }
    }

    private static void draw(GuiGraphicsExtractor g, Minecraft mc, Player player) {
        ItemStack wandStack = player.getMainHandItem().getItem() instanceof WandItem ? player.getMainHandItem()
                : player.getOffhandItem().getItem() instanceof WandItem ? player.getOffhandItem() : ItemStack.EMPTY;
        float mana = Mana.get(player);
        int max = Mana.max(player);
        if (wandStack.isEmpty() && mana >= max) return;

        int x = g.guiWidth() / 2 + 91 + 6 + SpellwrightConfig.get().hudOffsetX;
        if (player.getMainArm() == HumanoidArm.LEFT && !player.getOffhandItem().isEmpty()) x += 29;
        int bottom = g.guiHeight() - 2 + SpellwrightConfig.get().hudOffsetY;

        int crystals = (max + PER_CRYSTAL - 1) / PER_CRYSTAL;
        int rows = (crystals + PER_ROW - 1) / PER_ROW;
        for (int i = 0; i < crystals; i++) {
            int row = i / PER_ROW;
            int cx = x + (i % PER_ROW) * 8;
            int cy = bottom - 9 - row * 9;
            float fill = (mana - i * PER_CRYSTAL) / PER_CRYSTAL;
            int u = fill >= 0.999F ? 0 : fill >= 0.5F ? 9 : 18;
            g.blit(GuiPipeline.TEXTURED, CRYSTALS, cx, cy, u, 0, 9, 9, 27, 9);
        }
        int top = bottom - 9 - (rows - 1) * 9;
        String amount = (int) mana + "/" + max;
        g.text(mc.font, amount, x + Math.min(crystals, PER_ROW) * 8 + 3, bottom - 8, 0xFFC9A6F5, true);

        if (!wandStack.isEmpty()) {
            Spell spell = WandItem.spells(wandStack).selectedSpell();
            int sy = top - 18;
            if (spell == null) {
                g.text(mc.font, Component.translatable("spellwright.hud.no_spells"), x, sy + 4, 0xFFA0A0A0, true);
            } else {
                g.blit(GuiPipeline.TEXTURED, spell.icon(), x, sy, 0, 0, 16, 16, 16, 16);
                WandItem wand = (WandItem) wandStack.getItem();
                boolean enough = Mana.has(player, wand.cost(spell));
                g.text(mc.font, spell.displayName(), x + 19, sy + 4, enough ? 0xFF000000 | spell.school().color : 0xFF808080, true);
                float cd = player.getCooldowns().getCooldownPercent(wandStack, 0.0F);
                if (cd > 0) {
                    int h = Math.round(16 * cd);
                    g.fill(x, sy + 16 - h, x + 16, sy + 16, 0x90FFFFFF);
                }
            }
        }
    }
}
