package com.mohgworks.spellwright.item;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

/** A Mage Robe piece: plain armor plus a mana bonus shown in the tooltip. */
public class RobeItem extends ArmorItem {
    public RobeItem(net.minecraft.core.Holder<net.minecraft.world.item.ArmorMaterial> material, Type type, Properties properties) {
        super(material, type, properties);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> builder, TooltipFlag flag) {
        RobeBonus bonus = stack.get(ModComponents.ROBE_BONUS);
        if (bonus == null) return;
        builder.add(Component.translatable("spellwright.robe.mana", bonus.mana()).withColor(0xB070F0));
        if (bonus.regenPercent() > 0) {
            builder.add(Component.translatable("spellwright.robe.regen", bonus.regenPercent()).withColor(0xB070F0));
        }
    }
}
