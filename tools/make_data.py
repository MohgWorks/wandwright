"""(1.21.1 branch) Writes Spellwright's JSON: item model definitions, models, blockstates, recipes, advancements,
loot tables, tags, equipment and the English lang file. Usage: python3 tools/make_data.py"""
import json, os
R = os.path.join(os.path.dirname(__file__), '..', 'common/src/main/resources')
A = R + '/assets/spellwright'; D = R + '/data/spellwright'
def w(path, obj):
    if '/items/' in path or '/equipment/' in path: return  # 26.x only
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, 'w') as f: json.dump(obj, f, indent=2); f.write('\n')

SCHOOLS = ['ember', 'frost', 'storm', 'verdant', 'ender', 'echo']
SPELLS = [  # name, school, title, description
 ('firebolt', 'ember', 'Firebolt', 'A bolt of fire that sets the target alight.'),
 ('flame_dash', 'ember', 'Flame Dash', 'Dash forward, burning everything in your path.'),
 ('fireball', 'ember', 'Fireball', 'An exploding ball of fire. Doesn\'t break blocks by default.'),
 ('frost_bolt', 'frost', 'Frost Bolt', 'Slows and freezes the target. Freezes water where it lands.'),
 ('ice_wall', 'frost', 'Ice Wall', 'Raises a wall of ice in front of you that melts after 10 seconds.'),
 ('blizzard', 'frost', 'Blizzard', 'A 6 second snowstorm where you aim that slows and freezes.'),
 ('spark', 'storm', 'Spark', 'A zap that jumps to two more enemies.'),
 ('gust', 'storm', 'Gust', 'Blasts enemies back. Aim down to launch yourself up.'),
 ('thunderstrike', 'storm', 'Thunderstrike', 'Calls lightning down where you aim.'),
 ('mend', 'verdant', 'Mend', 'Heals you, or the friend you\'re looking at.'),
 ('entangle', 'verdant', 'Entangle', 'Roots enemies in place for 3 seconds.'),
 ('overgrowth', 'verdant', 'Overgrowth', 'Grows the plants around you and heals nearby friends.'),
 ('blink', 'ender', 'Blink', 'Teleport up to 8 blocks where you look.'),
 ('pocket_void', 'ender', 'Pocket Void', 'Opens your ender chest anywhere.'),
 ('recall', 'ender', 'Recall', 'Stand still for 5 seconds to go home to your spawn point.'),
 ('echo_sight', 'echo', 'Echo Sight', 'Shows every creature within 32 blocks through walls.'),
 ('silence', 'echo', 'Silence', 'For 8 seconds mobs lose track of you and sculk can\'t hear you.'),
 ('sonic_pulse', 'echo', 'Sonic Pulse', 'A sonic beam that goes through armor.'),
]
WANDS = ['apprentice_wand', 'adept_wand', 'master_wand', 'archmage_wand']
ROBES = ['mage_hood', 'mage_robe', 'mage_leggings', 'mage_boots']
ROBE_COLOR = 0x5B3A9E - (1 << 32) if 0x5B3A9E >= (1 << 31) else (0xFF000000 | 0x5B3A9E) - (1 << 32)

def gen_model(name, layers):
    w(f'{A}/models/item/{name}.json', {'parent': 'minecraft:item/generated', 'textures': {f'layer{i}': l for i, l in enumerate(layers)}})

# items
for n in WANDS:
    gen_model(n, [f'spellwright:item/{n}'])
    w(f'{A}/models/item/{n}.json', {'parent': 'minecraft:item/handheld', 'textures': {'layer0': f'spellwright:item/{n}'}})
    w(f'{A}/items/{n}.json', {'model': {'type': 'minecraft:model', 'model': f'spellwright:item/{n}'}})
for s in SCHOOLS:
    gen_model(f'{s}_spell_page', [f'spellwright:item/{s}_spell_page'])
    gen_model(f'{s}_orb', [f'spellwright:item/{s}_orb'])
    w(f'{A}/items/{s}_orb.json', {'model': {'type': 'minecraft:model', 'model': f'spellwright:item/{s}_orb'}})
w(f'{A}/models/item/spell_page.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'spellwright:item/spell_page'},
    'overrides': [{'predicate': {'spellwright:school': (i + 1) / 10 - 0.05}, 'model': f'spellwright:item/{s}_spell_page'} for i, s in enumerate(SCHOOLS)]})
w(f'{A}/items/spell_page.json', {'model': {'type': 'minecraft:select', 'property': 'minecraft:component', 'component': 'spellwright:spell',
    'cases': [{'when': f'spellwright:{n}', 'model': {'type': 'minecraft:model', 'model': f'spellwright:item/{s}_spell_page'}} for n, s, _, _ in SPELLS],
    'fallback': {'type': 'minecraft:model', 'model': 'spellwright:item/spell_page'}}})
for n in ROBES:
    gen_model(n, [f'spellwright:item/{n}', f'spellwright:item/{n}_overlay'])
    w(f'{A}/items/{n}.json', {'model': {'type': 'minecraft:model', 'model': f'spellwright:item/{n}', 'tints': [{'type': 'minecraft:dye', 'default': ROBE_COLOR}]}})
w(f'{A}/equipment/mage.json', {'layers': {
    'humanoid': [{'texture': 'spellwright:mage', 'dyeable': {'color_when_undyed': ROBE_COLOR}}, {'texture': 'spellwright:mage_overlay'}],
    'humanoid_leggings': [{'texture': 'spellwright:mage', 'dyeable': {'color_when_undyed': ROBE_COLOR}}, {'texture': 'spellwright:mage_overlay'}]}})

# blocks
w(f'{A}/blockstates/arcane_table.json', {'variants': {'': {'model': 'spellwright:block/arcane_table'}}})
w(f'{A}/models/block/arcane_table.json', {'parent': 'minecraft:block/cube', 'textures': {
    'down': 'minecraft:block/dark_oak_planks', 'up': 'spellwright:block/arcane_table_top', 'particle': 'spellwright:block/arcane_table_side',
    'north': 'spellwright:block/arcane_table_side', 'south': 'spellwright:block/arcane_table_side',
    'east': 'spellwright:block/arcane_table_side', 'west': 'spellwright:block/arcane_table_side'}})
w(f'{A}/items/arcane_table.json', {'model': {'type': 'minecraft:model', 'model': 'spellwright:block/arcane_table'}})
w(f'{A}/blockstates/conjured_ice.json', {'variants': {'': {'model': 'spellwright:block/conjured_ice'}}})
w(f'{A}/models/block/conjured_ice.json', {'parent': 'minecraft:block/cube_all', 'textures': {'all': 'spellwright:block/conjured_ice'}})
w(f'{D}/loot_table/blocks/arcane_table.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'bonus_rolls': 0,
    'entries': [{'type': 'minecraft:item', 'name': 'spellwright:arcane_table'}], 'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
w(R + '/data/minecraft/tags/block/mineable/axe.json', {'values': ['spellwright:arcane_table']})
w(R + '/data/minecraft/tags/block/mineable/pickaxe.json', {'values': ['spellwright:conjured_ice']})

# recipes
def shaped(name, pattern, key, result, count=1):
    w(f'{D}/recipe/{name}.json', {'type': 'minecraft:crafting_shaped', 'category': 'equipment', 'pattern': pattern,
        'key': {k: ({'tag': v[1:]} if v.startswith('#') else {'item': v}) for k, v in key.items()}, 'result': {'id': result, 'count': count}})
shaped('apprentice_wand', ['  A', ' S ', 'S  '], {'A': 'minecraft:amethyst_shard', 'S': 'minecraft:stick'}, 'spellwright:apprentice_wand')
shaped('arcane_table', [' B ', 'APA', 'OOO'], {'B': 'minecraft:book', 'A': 'minecraft:amethyst_shard', 'P': '#minecraft:planks', 'O': 'minecraft:obsidian'}, 'spellwright:arcane_table')
robe_patterns = {'mage_hood': ['WWW', 'WAW'], 'mage_robe': ['WAW', 'WWW', 'WWW'], 'mage_leggings': ['WWW', 'WAW', 'W W'], 'mage_boots': ['W W', 'LAL']}
for n, pat in robe_patterns.items():
    key = {'W': '#minecraft:wool', 'A': 'minecraft:amethyst_shard'}
    if 'L' in ''.join(pat): key['L'] = 'minecraft:leather'
    shaped(n, pat, key, f'spellwright:{n}')

# robes are dyed like leather armor (vanilla armor_dye recipe reads this tag)
w(R + '/data/minecraft/tags/item/dyeable.json', {'values': [f'spellwright:{n}' for n in ROBES]})

# advancements
def adv(path, icon, title, desc, parent=None, criteria=None, frame='task', hidden=False, toast=True):
    obj = {'display': {'icon': {'id': icon}, 'title': {'translate': f'advancements.spellwright.{path.replace("/", ".")}.title'},
           'description': {'translate': f'advancements.spellwright.{path.replace("/", ".")}.description'},
           'frame': frame, 'show_toast': toast, 'announce_to_chat': toast, 'hidden': hidden},
           'criteria': criteria or {'done': {'trigger': 'minecraft:impossible'}}}
    if parent: obj['parent'] = parent
    else: obj['display']['background'] = 'minecraft:block/amethyst_block'
    w(f'{D}/advancement/{path}.json', obj)
    LANG[f'advancements.spellwright.{path.replace("/", ".")}.title'] = title
    LANG[f'advancements.spellwright.{path.replace("/", ".")}.description'] = desc
LANG = {}
def has(item): return {'has': {'trigger': 'minecraft:inventory_changed', 'conditions': {'items': [{'items': item}]}}}
adv('root', 'spellwright:apprentice_wand', 'Spellwright', 'Make an Apprentice Wand', criteria=has('spellwright:apprentice_wand'), toast=False)
adv('first_spell', 'spellwright:firebolt_orb' if False else 'spellwright:ember_orb', 'Abracadabra', 'Cast your first spell', 'spellwright:root')
adv('arcane_table', 'spellwright:arcane_table', 'Desk Job', 'Make an Arcane Table', 'spellwright:root', has('spellwright:arcane_table'))
adv('archmage', 'spellwright:archmage_wand', 'Archmage', 'Upgrade a wand all the way to Archmage', 'spellwright:arcane_table', has('spellwright:archmage_wand'), frame='challenge')
adv('robes', 'spellwright:mage_robe', 'Dressed for the Part', 'Make a Mage Robe', 'spellwright:root', has('spellwright:mage_robe'))
adv('echo', 'spellwright:echo_orb', 'Whispers from Below', 'Cast an Echo spell found in an ancient city', 'spellwright:first_spell', frame='goal')
REACT = [('thermal_shock', 'Thermal Shock', 'Hit a Chilled target with Ember', 'spellwright:ember_orb'),
         ('steam_burst', 'Steam Burst', 'Hit a Scorched target with Frost', 'spellwright:frost_orb'),
         ('shatter', 'Shatter', 'Hit a Chilled target with Storm', 'spellwright:storm_orb'),
         ('wildfire', 'Wildfire', 'Hit a Rooted target with Ember', 'spellwright:verdant_orb'),
         ('conduct', 'Conduct', 'Hit a Charged target with Storm while it\'s wet', 'spellwright:storm_orb')]
for k, t, d, icon in REACT:
    adv(f'reaction/{k}', icon, t, d, 'spellwright:first_spell')
adv('chemist', 'spellwright:master_wand', 'Chemist', 'Set off all five reactions', 'spellwright:reaction/thermal_shock',
    {k: {'trigger': 'minecraft:impossible'} for k, _, _, _ in REACT}, frame='challenge')

# lang
L = {
 'itemGroup.spellwright': 'Spellwright',
 'item.spellwright.apprentice_wand': 'Apprentice Wand', 'item.spellwright.adept_wand': 'Adept Wand',
 'item.spellwright.master_wand': 'Master Wand', 'item.spellwright.archmage_wand': 'Archmage Wand',
 'item.spellwright.spell_page': 'Blank Spell Page', 'item.spellwright.spell_page.named': 'Spell Page: %s',
 'item.spellwright.mage_hood': 'Mage Hood', 'item.spellwright.mage_robe': 'Mage Robe',
 'item.spellwright.mage_leggings': 'Mage Leggings', 'item.spellwright.mage_boots': 'Mage Boots',
 'block.spellwright.arcane_table': 'Arcane Table', 'block.spellwright.conjured_ice': 'Conjured Ice',
 'entity.spellwright.spell_bolt': 'Spell Bolt', 'entity.spellwright.spell_zone': 'Spell Area',
 'container.spellwright.arcane_table': 'Arcane Table',
 'container.spellwright.arcane_table.help': 'Write spell pages or bind them to wands',
 'container.spellwright.arcane_table.write': 'Write a spell page',
 'container.spellwright.arcane_table.bind': 'Bind the spell to the wand',
 'container.spellwright.arcane_table.wipe': 'Wipe the selected spell',
 'container.spellwright.arcane_table.upgrade': 'Upgrade the wand',
 'effect.spellwright.scorched': 'Scorched', 'effect.spellwright.chilled': 'Chilled', 'effect.spellwright.charged': 'Charged',
 'effect.spellwright.rooted': 'Rooted', 'effect.spellwright.stunned': 'Stunned', 'effect.spellwright.silenced': 'Silenced',
 'key.spellwright.next_spell': 'Next spell (sneak: previous)', 'key.spellwright.previous_spell': 'Previous spell',
 'key.categories.spellwright': 'Spellwright',
 'spellwright.mana': 'mana',
 'spellwright.hud.no_spells': 'No spells',
 'spellwright.cost': 'Cost: %s levels',
 'spellwright.wand.empty': 'No spells. Bind a spell page at an Arcane Table.',
 'spellwright.wand.no_mana': 'Not enough mana',
 'spellwright.wand.disabled': 'That spell is turned off on this server',
 'spellwright.wand.slots': 'Spells: %s/%s',
 'spellwright.wand.max_tier': 'Holds spells up to %s',
 'spellwright.wand.discount': '%s%% less mana',
 'spellwright.wand.hint_switch': 'Press V to switch spells (sneak + V to go back)',
 'spellwright.wand.hint_bind': 'Bind spell pages at an Arcane Table',
 'spellwright.page.cost': '%s mana, %s s cooldown',
 'spellwright.page.hint': 'Bind it to a wand at an Arcane Table, or sneak + use to read it once',
 'spellwright.bind.already': 'The wand already knows this spell',
 'spellwright.bind.full': 'The wand has no free slot',
 'spellwright.bind.tier': 'This wand only holds spells up to %s',
 'spellwright.bind.tier_short': 'Spell too strong for this wand',
 'spellwright.wipe.empty': 'The wand has no spells to wipe',
 'spellwright.robe.mana': '+%s Max Mana', 'spellwright.robe.regen': '+%s%% Mana Regen',
 'spellwright.recall.start': 'Recalling... stand still', 'spellwright.recall.cancelled': 'Recall cancelled',
 'spellwright.recall.done': 'Home sweet home',
 'spellwright.tier.novice': 'Novice', 'spellwright.tier.adept': 'Adept', 'spellwright.tier.master': 'Master',
 'spellwright.reaction.thermal_shock': 'Thermal Shock!', 'spellwright.reaction.steam_burst': 'Steam Burst!',
 'spellwright.reaction.shatter': 'Shatter!', 'spellwright.reaction.wildfire': 'Wildfire!', 'spellwright.reaction.conduct': 'Conduct!',
}
for s in SCHOOLS:
    L[f'spellwright.school.{s}'] = s.title()
    L[f'item.spellwright.{s}_orb'] = f'{s.title()} Orb'
for n, s, t, d in SPELLS:
    L[f'spell.spellwright.{n}'] = t; L[f'spell.spellwright.{n}.desc'] = d
L.update(LANG)
w(f'{A}/lang/en_us.json', L)
print('data written')
