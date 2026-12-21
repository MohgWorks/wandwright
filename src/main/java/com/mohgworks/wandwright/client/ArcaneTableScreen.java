package com.mohgworks.wandwright.client;

import com.mohgworks.wandwright.Wandwright;
import com.mohgworks.wandwright.menu.ArcaneTableMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.ItemCombinerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

public class ArcaneTableScreen extends ItemCombinerScreen<ArcaneTableMenu> {
    private static final ResourceLocation TEXTURE = Wandwright.id("textures/gui/container/arcane_table.png");
    /** The smithing table's red X, at (176, 0) in its texture on 1.20.1. */
    private static final ResourceLocation SMITHING = new ResourceLocation("textures/gui/container/smithing.png");

    public ArcaneTableScreen(ArcaneTableMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title, TEXTURE);
        this.titleLabelX = 8;
        this.titleLabelY = 6;
    }

    @Override
    protected void renderErrorIcon(GuiGraphics graphics, int xo, int yo) {
        boolean hasInput = menu.getSlot(0).hasItem() && (menu.getSlot(1).hasItem() || menu.getSlot(2).hasItem());
        if (hasInput && !menu.getSlot(menu.getResultSlot()).hasItem()) {
            graphics.blit(SMITHING, xo + 119, yo + 46, 176, 0, 28, 21);
        }
    }

    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        super.renderLabels(graphics, mouseX, mouseY);
        Component hint = switch (menu.getMode()) {
            case ArcaneTableMenu.WRITE -> Component.translatable("container.wandwright.arcane_table.write");
            case ArcaneTableMenu.BIND -> Component.translatable("container.wandwright.arcane_table.bind");
            case ArcaneTableMenu.WIPE -> Component.translatable("container.wandwright.arcane_table.wipe");
            case ArcaneTableMenu.UPGRADE -> Component.translatable("container.wandwright.arcane_table.upgrade");
            default -> switch (menu.getError()) {
                case ArcaneTableMenu.ERR_FULL -> Component.translatable("wandwright.bind.full");
                case ArcaneTableMenu.ERR_TIER -> Component.translatable("wandwright.bind.tier_short");
                case ArcaneTableMenu.ERR_ALREADY -> Component.translatable("wandwright.bind.already");
                case ArcaneTableMenu.ERR_EMPTY -> Component.translatable("wandwright.wipe.empty");
                default -> Component.translatable("container.wandwright.arcane_table.help");
            };
        };
        graphics.drawString(this.font, hint, 8, 20, 0xFF5A3F7A, false);

        int cost = menu.getCost();
        if (cost > 0 && menu.getSlot(menu.getResultSlot()).hasItem()) {
            boolean ok = this.minecraft.player.getAbilities().instabuild || this.minecraft.player.experienceLevel >= cost;
            Component line = Component.translatable("wandwright.cost", cost);
            int tx = this.imageWidth - 8 - this.font.width(line) - 2;
            graphics.fill(tx - 2, 67, this.imageWidth - 8, 79, 0x4F000000);
            graphics.drawString(this.font, line, tx, 69, ok ? 0xFF80FF20 : 0xFFFF6060, true);
        }
    }
}
