package com.mohgworks.spellwright.item;

import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

/** A Mage Robe piece: plain armor plus a mana bonus shown in the tooltip. */
public class RobeItem extends Item {
    public RobeItem(Properties properties) {
        super(properties);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> builder, TooltipFlag flag) {
        RobeBonus bonus = stack.get(ModComponents.ROBE_BONUS);
        if (bonus == null) return;
        builder.accept(Component.translatable("spellwright.robe.mana", bonus.mana()).withColor(0xB070F0));
        if (bonus.regenPercent() > 0) {
            builder.accept(Component.translatable("spellwright.robe.regen", bonus.regenPercent()).withColor(0xB070F0));
        }
    }
}
