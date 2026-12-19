package com.mohgworks.spellwright;

import com.google.gson.JsonParser;
import com.mohgworks.spellwright.spell.School;
import com.mohgworks.spellwright.spell.Spell;
import com.mohgworks.spellwright.spell.Spells;
import com.mohgworks.spellwright.spell.Tier;
import com.mojang.serialization.JsonOps;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;

/** Spell pages in vanilla chests. Both loaders call {@link #extraPool} while loot tables load. */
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
            Map.entry("minecraft:chests/trial_chambers/reward_ominous_rare", new Rule(MASTER, 20)),
            Map.entry("minecraft:chests/ancient_city", new Rule(ECHO, 25)));

    private Loot() {}

    public static Optional<LootPool> extraPool(ResourceKey<LootTable> table, HolderLookup.Provider registries) {
        if (!SpellwrightConfig.get().lootPages) return Optional.empty();
        Rule rule = RULES.get(table.location().toString());
        if (rule == null) return Optional.empty();
        List<String> entries = new ArrayList<>();
        int total = 0;
        for (Spell spell : Spells.all()) {
            if (!rule.spells().test(spell) || Spells.isDisabled(spell)) continue;
            int weight = switch (spell.tier()) {
                case NOVICE -> 6;
                case ADEPT -> 3;
                case MASTER -> 2;
            };
            total += weight;
            entries.add("""
                    {"type":"minecraft:item","name":"spellwright:spell_page","weight":%d,
                     "functions":[{"function":"minecraft:set_components","components":{"spellwright:spell":"%s"}}]}"""
                    .formatted(weight, spell.id()));
        }
        if (entries.isEmpty()) return Optional.empty();
        int chance = Math.max(1, Math.min(100, rule.chance()));
        int empty = chance >= 100 ? 0 : Math.round(total * (100 - chance) / (float) chance);
        if (empty > 0) entries.add("{\"type\":\"minecraft:empty\",\"weight\":%d}".formatted(empty));
        String json = "{\"rolls\":1,\"entries\":[" + String.join(",", entries) + "]}";
        return LootPool.CODEC.parse(RegistryOps.create(JsonOps.INSTANCE, registries), JsonParser.parseString(json))
                .resultOrPartial(error -> Spellwright.LOGGER.error("[Spellwright] Could not build the loot pool for {}: {}", table.location(), error));
    }
}
