"""(1.21.1 branch) Writes Wandwright's JSON: item model definitions, models, blockstates, recipes, advancements,
loot tables, tags, equipment and the English lang file. Usage: python3 tools/make_data.py"""
import json, os
R = os.path.join(os.path.dirname(__file__), '..', 'common/src/main/resources')
A = R + '/assets/wandwright'; D = R + '/data/wandwright'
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
    gen_model(n, [f'wandwright:item/{n}'])
    w(f'{A}/models/item/{n}.json', {'parent': 'minecraft:item/handheld', 'textures': {'layer0': f'wandwright:item/{n}'}})
    w(f'{A}/items/{n}.json', {'model': {'type': 'minecraft:model', 'model': f'wandwright:item/{n}'}})
for s in SCHOOLS:
    gen_model(f'{s}_spell_page', [f'wandwright:item/{s}_spell_page'])
    gen_model(f'{s}_orb', [f'wandwright:item/{s}_orb'])
    w(f'{A}/items/{s}_orb.json', {'model': {'type': 'minecraft:model', 'model': f'wandwright:item/{s}_orb'}})
w(f'{A}/models/item/spell_page.json', {'parent': 'minecraft:item/generated', 'textures': {'layer0': 'wandwright:item/spell_page'},
    'overrides': [{'predicate': {'wandwright:school': (i + 1) / 10 - 0.05}, 'model': f'wandwright:item/{s}_spell_page'} for i, s in enumerate(SCHOOLS)]})
w(f'{A}/items/spell_page.json', {'model': {'type': 'minecraft:select', 'property': 'minecraft:component', 'component': 'wandwright:spell',
    'cases': [{'when': f'wandwright:{n}', 'model': {'type': 'minecraft:model', 'model': f'wandwright:item/{s}_spell_page'}} for n, s, _, _ in SPELLS],
    'fallback': {'type': 'minecraft:model', 'model': 'wandwright:item/spell_page'}}})
for n in ROBES:
    gen_model(n, [f'wandwright:item/{n}', f'wandwright:item/{n}_overlay'])
    w(f'{A}/items/{n}.json', {'model': {'type': 'minecraft:model', 'model': f'wandwright:item/{n}', 'tints': [{'type': 'minecraft:dye', 'default': ROBE_COLOR}]}})
w(f'{A}/equipment/mage.json', {'layers': {
    'humanoid': [{'texture': 'wandwright:mage', 'dyeable': {'color_when_undyed': ROBE_COLOR}}, {'texture': 'wandwright:mage_overlay'}],
    'humanoid_leggings': [{'texture': 'wandwright:mage', 'dyeable': {'color_when_undyed': ROBE_COLOR}}, {'texture': 'wandwright:mage_overlay'}]}})

# blocks
w(f'{A}/blockstates/arcane_table.json', {'variants': {'': {'model': 'wandwright:block/arcane_table'}}})
w(f'{A}/models/block/arcane_table.json', {'parent': 'minecraft:block/cube', 'textures': {
    'down': 'minecraft:block/dark_oak_planks', 'up': 'wandwright:block/arcane_table_top', 'particle': 'wandwright:block/arcane_table_side',
    'north': 'wandwright:block/arcane_table_side', 'south': 'wandwright:block/arcane_table_side',
    'east': 'wandwright:block/arcane_table_side', 'west': 'wandwright:block/arcane_table_side'}})
w(f'{A}/models/item/arcane_table.json', {'parent': 'wandwright:block/arcane_table'})
w(f'{A}/items/arcane_table.json', {'model': {'type': 'minecraft:model', 'model': 'wandwright:block/arcane_table'}})
w(f'{A}/blockstates/conjured_ice.json', {'variants': {'': {'model': 'wandwright:block/conjured_ice'}}})
w(f'{A}/models/block/conjured_ice.json', {'parent': 'minecraft:block/cube_all', 'textures': {'all': 'wandwright:block/conjured_ice'}})
w(f'{D}/loot_table/blocks/arcane_table.json', {'type': 'minecraft:block', 'pools': [{'rolls': 1, 'bonus_rolls': 0,
    'entries': [{'type': 'minecraft:item', 'name': 'wandwright:arcane_table'}], 'conditions': [{'condition': 'minecraft:survives_explosion'}]}]})
w(R + '/data/minecraft/tags/block/mineable/axe.json', {'values': ['wandwright:arcane_table']})
w(R + '/data/minecraft/tags/block/mineable/pickaxe.json', {'values': ['wandwright:conjured_ice']})

# recipes
def shaped(name, pattern, key, result, count=1):
    w(f'{D}/recipe/{name}.json', {'type': 'minecraft:crafting_shaped', 'category': 'equipment', 'pattern': pattern,
        'key': {k: ({'tag': v[1:]} if v.startswith('#') else {'item': v}) for k, v in key.items()}, 'result': {'id': result, 'count': count}})
shaped('apprentice_wand', ['  A', ' S ', 'S  '], {'A': 'minecraft:amethyst_shard', 'S': 'minecraft:stick'}, 'wandwright:apprentice_wand')
shaped('arcane_table', [' B ', 'APA', 'OOO'], {'B': 'minecraft:book', 'A': 'minecraft:amethyst_shard', 'P': '#minecraft:planks', 'O': 'minecraft:obsidian'}, 'wandwright:arcane_table')
robe_patterns = {'mage_hood': ['WWW', 'WAW'], 'mage_robe': ['WAW', 'WWW', 'WWW'], 'mage_leggings': ['WWW', 'WAW', 'W W'], 'mage_boots': ['W W', 'LAL']}
for n, pat in robe_patterns.items():
    key = {'W': '#minecraft:wool', 'A': 'minecraft:amethyst_shard'}
    if 'L' in ''.join(pat): key['L'] = 'minecraft:leather'
    shaped(n, pat, key, f'wandwright:{n}')

# robes are dyed like leather armor (vanilla armor_dye recipe reads this tag)
w(R + '/data/minecraft/tags/item/dyeable.json', {'values': [f'wandwright:{n}' for n in ROBES]})

# advancements
def adv(path, icon, title, desc, parent=None, criteria=None, frame='task', hidden=False, toast=True):
    obj = {'display': {'icon': {'id': icon}, 'title': {'translate': f'advancements.wandwright.{path.replace("/", ".")}.title'},
           'description': {'translate': f'advancements.wandwright.{path.replace("/", ".")}.description'},
           'frame': frame, 'show_toast': toast, 'announce_to_chat': toast, 'hidden': hidden},
           'criteria': criteria or {'done': {'trigger': 'minecraft:impossible'}}}
    if parent: obj['parent'] = parent
    else: obj['display']['background'] = 'minecraft:block/amethyst_block'
    w(f'{D}/advancement/{path}.json', obj)
    LANG[f'advancements.wandwright.{path.replace("/", ".")}.title'] = title
    LANG[f'advancements.wandwright.{path.replace("/", ".")}.description'] = desc
LANG = {}
def has(item): return {'has': {'trigger': 'minecraft:inventory_changed', 'conditions': {'items': [{'items': item}]}}}
adv('root', 'wandwright:apprentice_wand', 'Wandwright', 'Make an Apprentice Wand', criteria=has('wandwright:apprentice_wand'), toast=False)
adv('first_spell', 'wandwright:firebolt_orb' if False else 'wandwright:ember_orb', 'Abracadabra', 'Cast your first spell', 'wandwright:root')
adv('arcane_table', 'wandwright:arcane_table', 'Desk Job', 'Make an Arcane Table', 'wandwright:root', has('wandwright:arcane_table'))
adv('archmage', 'wandwright:archmage_wand', 'Archmage', 'Upgrade a wand all the way to Archmage', 'wandwright:arcane_table', has('wandwright:archmage_wand'), frame='challenge')
adv('robes', 'wandwright:mage_robe', 'Dressed for the Part', 'Make a Mage Robe', 'wandwright:root', has('wandwright:mage_robe'))
adv('echo', 'wandwright:echo_orb', 'Whispers from Below', 'Cast an Echo spell found in an ancient city', 'wandwright:first_spell', frame='goal')
REACT = [('thermal_shock', 'Thermal Shock', 'Hit a Chilled target with Ember', 'wandwright:ember_orb'),
         ('steam_burst', 'Steam Burst', 'Hit a Scorched target with Frost', 'wandwright:frost_orb'),
         ('shatter', 'Shatter', 'Hit a Chilled target with Storm', 'wandwright:storm_orb'),
         ('wildfire', 'Wildfire', 'Hit a Rooted target with Ember', 'wandwright:verdant_orb'),
         ('conduct', 'Conduct', 'Hit a Charged target with Storm while it\'s wet', 'wandwright:storm_orb')]
for k, t, d, icon in REACT:
    adv(f'reaction/{k}', icon, t, d, 'wandwright:first_spell')
adv('chemist', 'wandwright:master_wand', 'Chemist', 'Set off all five reactions', 'wandwright:reaction/thermal_shock',
    {k: {'trigger': 'minecraft:impossible'} for k, _, _, _ in REACT}, frame='challenge')

# lang
L = {
 'itemGroup.wandwright': 'Wandwright',
 'item.wandwright.apprentice_wand': 'Apprentice Wand', 'item.wandwright.adept_wand': 'Adept Wand',
 'item.wandwright.master_wand': 'Master Wand', 'item.wandwright.archmage_wand': 'Archmage Wand',
 'item.wandwright.spell_page': 'Blank Spell Page', 'item.wandwright.spell_page.named': 'Spell Page: %s',
 'item.wandwright.mage_hood': 'Mage Hood', 'item.wandwright.mage_robe': 'Mage Robe',
 'item.wandwright.mage_leggings': 'Mage Leggings', 'item.wandwright.mage_boots': 'Mage Boots',
 'block.wandwright.arcane_table': 'Arcane Table', 'block.wandwright.conjured_ice': 'Conjured Ice',
 'entity.wandwright.spell_bolt': 'Spell Bolt', 'entity.wandwright.spell_zone': 'Spell Area',
 'container.wandwright.arcane_table': 'Arcane Table',
 'container.wandwright.arcane_table.help': 'Write or bind spell pages',
 'container.wandwright.arcane_table.write': 'Write a spell page',
 'container.wandwright.arcane_table.bind': 'Bind the spell to the wand',
 'container.wandwright.arcane_table.wipe': 'Wipe the selected spell',
 'container.wandwright.arcane_table.upgrade': 'Upgrade the wand',
 'effect.wandwright.scorched': 'Scorched', 'effect.wandwright.chilled': 'Chilled', 'effect.wandwright.charged': 'Charged',
 'effect.wandwright.rooted': 'Rooted', 'effect.wandwright.stunned': 'Stunned', 'effect.wandwright.silenced': 'Silenced',
 'key.wandwright.next_spell': 'Next spell (sneak: previous)', 'key.wandwright.previous_spell': 'Previous spell',
 'key.categories.wandwright': 'Wandwright',
 'wandwright.mana': 'mana',
 'wandwright.hud.no_spells': 'No spells',
 'wandwright.cost': 'Cost: %s levels',
 'wandwright.wand.empty': 'No spells. Bind a spell page at an Arcane Table.',
 'wandwright.wand.no_mana': 'Not enough mana',
 'wandwright.wand.disabled': 'That spell is turned off on this server',
 'wandwright.wand.slots': 'Spells: %s/%s',
 'wandwright.wand.max_tier': 'Holds spells up to %s',
 'wandwright.wand.discount': '%s%% less mana',
 'wandwright.wand.hint_switch': 'Press V to switch spells (sneak + V to go back)',
 'wandwright.wand.hint_bind': 'Bind spell pages at an Arcane Table',
 'wandwright.page.cost': '%s mana, %s s cooldown',
 'wandwright.page.hint': 'Bind it to a wand at an Arcane Table, or sneak + use to read it once',
 'wandwright.bind.already': 'The wand already knows this spell',
 'wandwright.bind.full': 'The wand has no free slot',
 'wandwright.bind.tier': 'This wand only holds spells up to %s',
 'wandwright.bind.tier_short': 'Spell too strong for this wand',
 'wandwright.wipe.empty': 'The wand has no spells to wipe',
 'wandwright.robe.mana': '+%s Max Mana', 'wandwright.robe.regen': '+%s%% Mana Regen',
 'wandwright.recall.start': 'Recalling... stand still', 'wandwright.recall.cancelled': 'Recall cancelled',
 'wandwright.recall.done': 'Home sweet home',
 'wandwright.tier.novice': 'Novice', 'wandwright.tier.adept': 'Adept', 'wandwright.tier.master': 'Master',
 'wandwright.reaction.thermal_shock': 'Thermal Shock!', 'wandwright.reaction.steam_burst': 'Steam Burst!',
 'wandwright.reaction.shatter': 'Shatter!', 'wandwright.reaction.wildfire': 'Wildfire!', 'wandwright.reaction.conduct': 'Conduct!',
}
for s in SCHOOLS:
    L[f'wandwright.school.{s}'] = s.title()
    L[f'item.wandwright.{s}_orb'] = f'{s.title()} Orb'
for n, s, t, d in SPELLS:
    L[f'spell.wandwright.{n}'] = t; L[f'spell.wandwright.{n}.desc'] = d
L.update(LANG)
w(f'{A}/lang/en_us.json', L)
print('data written')
