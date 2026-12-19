package com.mohgworks.spellwright;

import com.mohgworks.spellwright.item.ModItems;
import com.mohgworks.spellwright.item.SpellPageItem;
import com.mohgworks.spellwright.spell.Spells;
import java.util.function.Consumer;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

/** Shared bits the loader entrypoints hook up. */
public final class Common {
    public static final ResourceKey<CreativeModeTab> TAB_KEY = ResourceKey.create(Registries.CREATIVE_MODE_TAB, Spellwright.id("spellwright"));
    public static final Component TAB_TITLE = Component.translatable("itemGroup.spellwright");

    private Common() {}

    public static ItemStack tabIcon() {
        return new ItemStack(ModItems.MASTER_WAND);
    }

    public static void fillTab(Consumer<ItemStack> output) {
        ModItems.TAB.forEach(item -> output.accept(new ItemStack(item)));
        Spells.all().forEach(spell -> output.accept(SpellPageItem.of(spell)));
    }
}
