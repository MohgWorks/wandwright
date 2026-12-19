package com.mohgworks.spellwright.client;

import com.mohgworks.spellwright.Spellwright;
import com.mohgworks.spellwright.menu.ArcaneTableMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.ItemCombinerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class ArcaneTableScreen extends ItemCombinerScreen<ArcaneTableMenu> {
    private static final ResourceLocation TEXTURE = Spellwright.id("textures/gui/container/arcane_table.png");
    private static final ResourceLocation ERROR_SPRITE = ResourceLocation.withDefaultNamespace("container/smithing/error");

    public ArcaneTableScreen(ArcaneTableMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, TEXTURE);
        this.titleLabelX = 8;
        this.titleLabelY = 6;
    }

    @Override
    protected void renderErrorIcon(GuiGraphics graphics, int xo, int yo) {
        boolean hasInput = menu.getSlot(0).hasItem() && (menu.getSlot(1).hasItem() || menu.getSlot(2).hasItem());
        if (hasInput && !menu.getSlot(menu.getResultSlot()).hasItem()) {
            graphics.blitSprite(ERROR_SPRITE, xo + 119, yo + 46, 28, 21);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderLabels(graphics, mouseX, mouseY);
        Component hint = switch (menu.getMode()) {
            case ArcaneTableMenu.WRITE -> Component.translatable("container.spellwright.arcane_table.write");
            case ArcaneTableMenu.BIND -> Component.translatable("container.spellwright.arcane_table.bind");
            case ArcaneTableMenu.WIPE -> Component.translatable("container.spellwright.arcane_table.wipe");
            case ArcaneTableMenu.UPGRADE -> Component.translatable("container.spellwright.arcane_table.upgrade");
            default -> switch (menu.getError()) {
                case ArcaneTableMenu.ERR_FULL -> Component.translatable("spellwright.bind.full");
                case ArcaneTableMenu.ERR_TIER -> Component.translatable("spellwright.bind.tier_short");
                case ArcaneTableMenu.ERR_ALREADY -> Component.translatable("spellwright.bind.already");
                case ArcaneTableMenu.ERR_EMPTY -> Component.translatable("spellwright.wipe.empty");
                default -> Component.translatable("container.spellwright.arcane_table.help");
            };
        };
        graphics.drawString(this.font, hint, 8, 20, 0xFF5A3F7A, false);

        int cost = menu.getCost();
        if (cost > 0 && menu.getSlot(menu.getResultSlot()).hasItem()) {
            boolean ok = this.minecraft.player.hasInfiniteMaterials() || this.minecraft.player.experienceLevel >= cost;
            Component line = Component.translatable("spellwright.cost", cost);
            int tx = this.imageWidth - 8 - this.font.width(line) - 2;
            graphics.fill(tx - 2, 67, this.imageWidth - 8, 79, 0x4F000000);
            graphics.drawString(this.font, line, tx, 69, ok ? 0xFF80FF20 : 0xFFFF6060, true);
        }
    }
}
