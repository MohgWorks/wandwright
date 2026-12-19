package com.mohgworks.spellwright.item;

import com.mohgworks.spellwright.spell.Spell;
import com.mohgworks.spellwright.spell.Spells;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/** The spells written into a wand, and which one is selected. */
public record WandSpells(List<ResourceLocation> spells, int selected) {
    public static final WandSpells EMPTY = new WandSpells(List.of(), 0);

    public static final Codec<WandSpells> CODEC = RecordCodecBuilder.create(i -> i.group(
            ResourceLocation.CODEC.listOf().fieldOf("spells").forGetter(WandSpells::spells),
            Codec.INT.optionalFieldOf("selected", 0).forGetter(WandSpells::selected)
    ).apply(i, WandSpells::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, WandSpells> STREAM_CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC.apply(ByteBufCodecs.list()), WandSpells::spells,
            ByteBufCodecs.VAR_INT, WandSpells::selected,
            WandSpells::new);

    public WandSpells {
        spells = List.copyOf(spells);
        selected = spells.isEmpty() ? 0 : Math.floorMod(selected, spells.size());
    }

    public @Nullable Spell selectedSpell() {
        return spells.isEmpty() ? null : Spells.get(spells.get(selected));
    }

    public WandSpells cycle(int step) {
        return spells.isEmpty() ? this : new WandSpells(spells, selected + step);
    }

    public WandSpells add(Spell spell) {
        List<ResourceLocation> list = new ArrayList<>(spells);
        list.add(spell.id());
        return new WandSpells(list, list.size() - 1);
    }

    public WandSpells removeSelected() {
        if (spells.isEmpty()) return this;
        List<ResourceLocation> list = new ArrayList<>(spells);
        list.remove(selected);
        return new WandSpells(list, selected);
    }

    public boolean contains(Spell spell) {
        return spells.contains(spell.id());
    }
}
