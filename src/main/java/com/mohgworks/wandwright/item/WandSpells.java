package com.mohgworks.wandwright.item;

import com.mohgworks.wandwright.spell.Spell;
import com.mohgworks.wandwright.spell.Spells;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

/** The spells written into a wand, and which one is selected. */
public record WandSpells(List<ResourceLocation> spells, int selected) {
    public static final WandSpells EMPTY = new WandSpells(List.of(), 0);

    public static WandSpells load(CompoundTag tag) {
        List<ResourceLocation> spells = new ArrayList<>();
        for (Tag entry : tag.getList("spells", Tag.TAG_STRING)) {
            ResourceLocation id = ResourceLocation.tryParse(entry.getAsString());
            if (id != null) spells.add(id);
        }
        return new WandSpells(spells, tag.getInt("selected"));
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        ListTag list = new ListTag();
        spells.forEach(id -> list.add(StringTag.valueOf(id.toString())));
        tag.put("spells", list);
        tag.putInt("selected", selected);
        return tag;
    }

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
