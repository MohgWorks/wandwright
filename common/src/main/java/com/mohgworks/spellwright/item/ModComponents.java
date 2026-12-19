package com.mohgworks.spellwright.item;

import com.mohgworks.spellwright.Spellwright;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

public final class ModComponents {
    /** Spells on a wand. */
    public static DataComponentType<WandSpells> WAND_SPELLS;
    /** The spell on a spell page. */
    public static DataComponentType<ResourceLocation> SPELL;
    /** Mana bonus of a Mage Robe piece. */
    public static DataComponentType<RobeBonus> ROBE_BONUS;

    private ModComponents() {}

    public static void register() {
        WAND_SPELLS = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Spellwright.id("wand_spells"),
                DataComponentType.<WandSpells>builder().persistent(WandSpells.CODEC).networkSynchronized(WandSpells.STREAM_CODEC)
                        .build());
        SPELL = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Spellwright.id("spell"),
                DataComponentType.<ResourceLocation>builder().persistent(ResourceLocation.CODEC).networkSynchronized(ResourceLocation.STREAM_CODEC.cast()).build());
        ROBE_BONUS = Registry.register(BuiltInRegistries.DATA_COMPONENT_TYPE, Spellwright.id("robe_bonus"),
                DataComponentType.<RobeBonus>builder().persistent(RobeBonus.CODEC).networkSynchronized(RobeBonus.STREAM_CODEC).build());
    }
}
