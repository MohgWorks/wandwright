package com.mohgworks.wandwright.item;

import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.DyeableArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/** A Mage Robe piece: dyeable armor (deep violet when undyed) plus a mana bonus shown in the tooltip. */
public class RobeItem extends DyeableArmorItem {
    private final RobeBonus bonus;

    public RobeItem(ArmorMaterial material, Type type, Properties properties, RobeBonus bonus) {
        super(material, type, properties);
        this.bonus = bonus;
    }

    public static @Nullable RobeBonus bonus(ItemStack stack) {
        return stack.getItem() instanceof RobeItem robe ? robe.bonus : null;
    }

    @Override
    public int getColor(ItemStack stack) {
        CompoundTag display = stack.getTagElement(TAG_DISPLAY);
        return display != null && display.contains(TAG_COLOR, 99) ? display.getInt(TAG_COLOR) : ModItems.ROBE_COLOR;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> builder, TooltipFlag flag) {
        builder.add(Component.translatable("wandwright.robe.mana", bonus.mana()).withStyle(style -> style.withColor(0xB070F0)));
        if (bonus.regenPercent() > 0) {
            builder.add(Component.translatable("wandwright.robe.regen", bonus.regenPercent()).withStyle(style -> style.withColor(0xB070F0)));
        }
    }
}
