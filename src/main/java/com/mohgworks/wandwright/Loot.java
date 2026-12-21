package com.mohgworks.wandwright;

import com.mohgworks.wandwright.item.ModItems;
import com.mohgworks.wandwright.item.SpellPageItem;
import com.mohgworks.wandwright.spell.School;
import com.mohgworks.wandwright.spell.Spell;
import com.mohgworks.wandwright.spell.Spells;
import com.mohgworks.wandwright.spell.Tier;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.entries.EmptyLootItem;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetNbtFunction;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

/** Spell pages in vanilla chests. Forge's LootTableLoadEvent calls {@link #extraPool}. */
public final class Loot {
    /** Chest table -> (which spells, chance in percent that the chest gets a page). */
    private record Rule(Predicate<Spell> spells, int chance) {}

    private static final Predicate<Spell> CRAFTABLE_LOW = s -> s.school() != School.ECHO && s.tier() != Tier.MASTER;
    private static final Predicate<Spell> MASTER = s -> s.school() != School.ECHO && s.tier() == Tier.MASTER;
    private static final Predicate<Spell> ECHO = s -> s.school() == School.ECHO;

    private static final Map<String, Rule> RULES = Map.ofEntries(
            Map.entry("minecraft:chests/simple_dungeon", new Rule(CRAFTABLE_LOW, 30)),
            Map.entry("minecraft:chests/abandoned_mineshaft", new Rule(CRAFTABLE_LOW, 15)),
            Map.entry("minecraft:chests/desert_pyramid", new Rule(CRAFTABLE_LOW, 30)),
            Map.entry("minecraft:chests/jungle_temple", new Rule(CRAFTABLE_LOW, 35)),
            Map.entry("minecraft:chests/igloo_chest", new Rule(s -> s.school() == School.FROST && s.tier() != Tier.MASTER, 60)),
            Map.entry("minecraft:chests/pillager_outpost", new Rule(CRAFTABLE_LOW, 25)),
            Map.entry("minecraft:chests/woodland_mansion", new Rule(s -> s.school() != School.ECHO, 50)),
            Map.entry("minecraft:chests/stronghold_library", new Rule(s -> s.school() != School.ECHO, 60)),
            Map.entry("minecraft:chests/end_city_treasure", new Rule(MASTER, 30)),
            Map.entry("minecraft:chests/ancient_city", new Rule(ECHO, 25)));

    private Loot() {}

    public static Optional<LootPool> extraPool(ResourceLocation table) {
        if (!WandwrightConfig.get().lootPages) return Optional.empty();
        Rule rule = RULES.get(table.toString());
        if (rule == null) return Optional.empty();
        LootPool.Builder pool = LootPool.lootPool().name("wandwright_spell_pages").setRolls(ConstantValue.exactly(1));
        int total = 0;
        for (Spell spell : Spells.all()) {
            if (!rule.spells().test(spell) || Spells.isDisabled(spell)) continue;
            int weight = switch (spell.tier()) {
                case NOVICE -> 6;
                case ADEPT -> 3;
                case MASTER -> 2;
            };
            total += weight;
            CompoundTag tag = new CompoundTag();
            tag.putString(SpellPageItem.TAG_SPELL, spell.id().toString());
            pool.add(LootItem.lootTableItem(ModItems.SPELL_PAGE).setWeight(weight).apply(SetNbtFunction.setTag(tag)));
        }
        if (total == 0) return Optional.empty();
        int chance = Math.max(1, Math.min(100, rule.chance()));
        int empty = chance >= 100 ? 0 : Math.round(total * (100 - chance) / (float) chance);
        if (empty > 0) pool.add(EmptyLootItem.emptyItem().setWeight(empty));
        return Optional.of(pool.build());
    }
}
