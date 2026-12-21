# Wandwright

Wands, spell pages and elemental reactions. Mix Ember, Frost, Storm and Verdant spells on the same target to set off combos. For Minecraft **1.21.1** on **Fabric** and **NeoForge** (this branch). The `main` branch is the Minecraft 26.4 version.

![Thunderstrike](docs/screenshots/thunderstrike.jpg)

## How it works

1. Craft an **Apprentice Wand** (two sticks and an amethyst shard, diagonal) and an **Arcane Table** (a book over amethyst shards and planks, on three obsidian).
2. At the table, **write a spell page**: paper + lapis lazuli + the spell's reagent, paid for with XP levels (3 for Novice, 8 for Adept, 15 for Master).
3. **Bind** the page to a wand: wand + page. Wand + paper wipes the selected spell.
4. Use the wand to cast. Press **V** to switch spells (sneak + V to go back). Spells cost mana; mana refills on its own a couple of seconds after your last cast.

You can also sneak + use a spell page to cast it once without a wand or mana.

![Arcane Table](docs/screenshots/arcane-table.jpg)

## Spells

| School | Novice | Adept | Master |
|---|---|---|---|
| Ember | Firebolt (coal) | Flame Dash (blaze powder) | Fireball (ghast tear) |
| Frost | Frost Bolt (snowball) | Ice Wall (packed ice) | Blizzard (blue ice) |
| Storm | Spark (copper ingot) | Gust (phantom membrane) | Thunderstrike (lightning rod) |
| Verdant | Mend (bone meal) | Entangle (glow berries) | Overgrowth (golden apple) |
| Ender | Blink (ender pearl) | Pocket Void (eye of ender) | Recall (shulker shell) |
| Echo | Echo Sight | Silence | Sonic Pulse |

Echo spells can't be written. Their pages are found in ancient cities. Other pages turn up in dungeons, mineshafts, temples, igloos, outposts, mansions, stronghold libraries, end cities and ominous trial vaults.

## Reactions

Ember, Frost, Storm and Verdant spells leave a mark on what they hit (Scorched, Chilled, Charged, Rooted). Hit a marked target with the right school for a reaction:

- **Thermal Shock**: Ember on a Chilled target. Big bonus damage.
- **Steam Burst**: Frost on a Scorched target. Knocks everything nearby back and blinds it.
- **Shatter**: Storm on a Chilled target. Stuns it, with extra damage if it's fully frozen.
- **Wildfire**: Ember on a Rooted target. Sets everything around it on fire.
- **Conduct**: Storm on a Charged target that's wet. Arcs to every wet enemy nearby.

![Thermal Shock](docs/screenshots/thermal-shock.jpg)

## Wands

| Wand | Spell slots | Spell tiers | Mana cost | Upgrade at the Arcane Table |
|---|---|---|---|---|
| Apprentice | 2 | Novice | 100% | |
| Adept | 3 | up to Adept | 90% | 2 copper ingots + amethyst block, 5 levels |
| Master | 4 | up to Master | 80% | 2 gold ingots + diamond, 10 levels |
| Archmage | 6 | up to Master | 70% | netherite ingot + echo shard, 20 levels |

Upgrades keep the wand's spells.

## Mage Robes

Hood, robe, leggings and boots made from wool and an amethyst shard (the boots also take leather). Light armor that adds max mana (+15/+25/+20/+10) and 10% faster mana regen per piece. Dye them like leather armor.

![Mage Robes](docs/screenshots/mage-robes.jpg)

## Advancements

Abracadabra, Desk Job, Dressed for the Part, Archmage, Whispers from Below, one for each reaction, and Chemist for all five.

## Config

`config/wandwright.json`: `spellsBreakBlocks` (default false), `pvpSpells` (true), `baseMaxMana` (100), `manaPerSecond` (2), `regenDelaySeconds` (2), `manaCostMultiplier` (1), `lootPages` (true), `disabledSpells` (list of spell names), `hudOffsetX`/`hudOffsetY`.

## Requirements

- Minecraft 1.21.1, Java 21
- Fabric Loader 0.16.9+ with Fabric API, or NeoForge 21.1+
- Install on both the server and the client.

## Building

```
./gradlew build
```

Gradle needs Java 25 to run (the mod itself compiles for Java 21). Jars land in `fabric/build/libs` and `neoforge/build/libs`. `tools/make_textures.py` draws every texture and `tools/make_data.py` writes the JSON (models, recipes, advancements, lang).

### Differences from the 26.4 version
- Frost Bolt turns water into frosted ice (Brittle Ice is 26.4 only).
- Spell cooldowns are tracked per spell by the mod (1.21.1 has no use-cooldown component), so they work the same way.

## License

MIT. Made by MohgWorks.
