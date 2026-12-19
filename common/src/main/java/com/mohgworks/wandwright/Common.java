package com.mohgworks.wandwright;

import com.mohgworks.wandwright.item.ModItems;
import com.mohgworks.wandwright.item.SpellPageItem;
import com.mohgworks.wandwright.spell.Spells;
import java.util.function.Consumer;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

/** Shared bits the loader entrypoints hook up. */
public final class Common {
    public static final ResourceKey<CreativeModeTab> TAB_KEY = ResourceKey.create(Registries.CREATIVE_MODE_TAB, Wandwright.id("wandwright"));
    public static final Component TAB_TITLE = Component.translatable("itemGroup.wandwright");

    private Common() {}

    public static ItemStack tabIcon() {
        return new ItemStack(ModItems.MASTER_WAND);
    }

    public static void fillTab(Consumer<ItemStack> output) {
        ModItems.TAB.forEach(item -> output.accept(new ItemStack(item)));
        Spells.all().forEach(spell -> output.accept(SpellPageItem.of(spell)));
    }
}
