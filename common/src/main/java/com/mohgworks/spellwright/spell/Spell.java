package com.mohgworks.spellwright.spell;

import com.mohgworks.spellwright.Spellwright;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.Nullable;

/**
 * One spell. {@code reagent} is the item the Arcane Table needs to write its page
 * (null for Echo spells, which only come from loot).
 */
public record Spell(String name, School school, Tier tier, int mana, int cooldownTicks,
                    java.util.function.@Nullable Supplier<Item> reagent, Action action) {

    @FunctionalInterface
    public interface Action {
        /** Runs on the server. Return false if nothing happened (no mana or cooldown is spent). */
        boolean cast(ServerLevel level, ServerPlayer caster);
    }

    public ResourceLocation id() {
        return Spellwright.id(name);
    }

    public Component displayName() {
        return Component.translatable("spell.spellwright." + name);
    }

    public Component description() {
        return Component.translatable("spell.spellwright." + name + ".desc");
    }

    public ResourceLocation icon() {
        return Spellwright.id("textures/gui/spell/" + name + ".png");
    }
}
