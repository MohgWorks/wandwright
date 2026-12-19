"""Builds every Spellwright texture. Usage: python3 tools/make_textures.py
Writes into common/src/main/resources/assets/spellwright/textures.
Wands, pages, Arcane Table and mana crystals come from art.py (the design sheet);
everything else is drawn here."""
import os, sys
sys.path.insert(0, os.path.dirname(__file__))
from PIL import Image
from art import WANDS, SCHOOLS, page, table_top, table_side, mana, C, sprite, PAGE

ROOT = os.path.join(os.path.dirname(__file__), '..', 'common/src/main/resources/assets/spellwright/textures')
def out(rel, im):
    p = os.path.join(ROOT, rel); os.makedirs(os.path.dirname(p), exist_ok=True); im.save(p)

def mix(a, b, t):
    return tuple(round(a[i] + (b[i] - a[i]) * t) for i in range(3)) + (255,)

def ramp(school):
    d, m, l, _ = SCHOOLS[school]
    return {'d': d, 'm': m, 'l': l, 'w': mix(l, (255, 255, 255), 0.6)}

# ---------- spell glyphs (12x12, letters d/m/l/w = school ramp) ----------
G = {
 'firebolt': ["............","........lww.",".......lwwl.","......mlwwl.",".....mmllm..","....dmmmm...","...ddmm.....","..d.dm......",".d..d.......","d...........","............","............"],
 'flame_dash': ["............","............","..d...m.....",".dd..mml....","dddmmmllw...","ddmmmlllww..","dddmmmllw...",".dd..mml....","..d...m.....","............","............","............"],
 'fireball': ["....dddd....","..ddmmmmdd..",".dmmllllmmd.",".dmlllwwlmd.","dmllwwwwlmmd","dmllwwwwllmd","dmmllwwllmmd","dmmmllllmmmd",".dmmmllmmmd.",".ddmmmmmmdd.","..dddmmddd..","....dddd...."],
 'frost_bolt': ["..........ww",".........wll","........wlm.",".......llm..","......llm...",".....lmm....","....lmd.....","...mmd......","..md........",".md.........","d...........","............"],
 'ice_wall': ["............","llllllllllll","lwwlmlwwlmlw","mmmmmmmmmmmm","lmlwwlmlwwlm","mmmmmmmmmmmm","lwwlmlwwlmlw","mmmmmmmmmmmm","lmlwwlmlwwlm","dddddddddddd","............","............"],
 'blizzard': ["...llll.....",".llwwwwll...","lwwwwwwwwll.","lwwwwwwwwwwl",".mmmmmmmmmm.","............",".w...w...w..","...w...w...w",".w...w...w..","...w...w...w",".w...w...w..","............"],
 'spark': [".......ww...","......wl....",".....wl.....","....wllll...",".......lm...","......lm....",".....lm.....","....md......","...md.......","..d.........","............","............"],
 'gust': ["............","..llllllw...",".l.......w..",".........l..",".lllllllll..","............","...wllllllll","..l.........","..l.........","...llllll...","............","............"],
 'thunderstrike': [".dddddddd...","dmmmmmmmmd..",".dddwwdddd..","....wl......","...wl.......","..wllll.....",".....lm.....","....lm......","...lm.......","..md........",".md.........","............"],
 'mend': ["............","....llll....","....lwwl....","....lwwl....",".llllwwllll.",".lwwwwwwwwl.",".lwwwwwwwwl.",".mmmmwwmmmm.","....mwwm....","....mwwm....","....mmmm....","............"],
 'entangle': ["..m......m..",".mlm....mlm.","..m.m..m.m..",".....mm.....","....mllm....","...ml..lm...","...ml..lm...","....mllm....",".....mm.....","..m.m..m.m..",".mlm....mlm.","..m......m.."],
 'overgrowth': ["............","...ll..ll...","..lwll.llw..","..lllmmlll..","...lm.mll...",".....mm.....",".....md.....",".....md.....","....dmmd....","..dddddddd..",".dddddddddd.","............"],
 'blink': ["............",".......mm...","......mllm..",".....mlwwlm.","d.d..mlwwlm.",".....mlwwlm.","d.d..mlwwlm.","......mllm..",".......mm...","............","............","............"],
 'pocket_void': ["............",".dddddddddd.",".dmmmmmmmmd.",".dmmmmmmmmd.",".dddddllddd.",".dmmmlwwlmd.",".dmmmmllmmd.",".dmmmmmmmmd.",".dmmmmmmmmd.",".dddddddddd.","............","............"],
 'recall': [".....dd.....","....dmmd....","...dmmmmd...","..dmmmmmmd..",".dmmmmmmmmd.","..mllllllm..","..mlw..wlm..","..mlw..wlm..","..mlw..wlm..","..mlwwwwlm..","..mmmmmmmm..","............"],
 'echo_sight': ["............","............","...mmmmmm...","..m.llll.m..",".m.lwwwwl.m.","m.lwwddwwl.m",".m.lwwwwl.m.","..m.llll.m..","...mmmmmm...","............","............","............"],
 'silence': ["............","..mmmmmmmm..",".m........m.","m..llllll..m","m.l......l.m","m.l.wwww.l.m","m.l.wwww.l.m","m.l......l.m","m..llllll..m",".m........m.","..mmmmmmmm..","............"],
 'sonic_pulse': ["............","..m......m..",".m..l..l..m.","m..l.ww.l..m","m.l.wwww.l.m","m.l.wwww.l.m","m..l.ww.l..m",".m..l..l..m.","..m......m..","............","............","............"],
}
SPELL_SCHOOL = {'firebolt':'ember','flame_dash':'ember','fireball':'ember','frost_bolt':'frost','ice_wall':'frost','blizzard':'frost',
  'spark':'storm','gust':'storm','thunderstrike':'storm','mend':'verdant','entangle':'verdant','overgrowth':'verdant',
  'blink':'ender','pocket_void':'ender','recall':'ender','echo_sight':'echo','silence':'echo','sonic_pulse':'echo'}

def glyph(name, school, size, off):
    im = Image.new('RGBA', (size, size), (0, 0, 0, 0))
    pal = ramp(school)
    for y, row in enumerate(G[name]):
        for x, ch in enumerate(row.ljust(12, '.')[:12]):
            if ch in pal: im.putpixel((x + off, y + off), pal[ch])
    return im

def spell_icon(name):
    school = SPELL_SCHOOL[name]
    d, m, l, _ = SCHOOLS[school]
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    bg = mix((16, 14, 24), m[:3], 0.18)
    for y in range(16):
        for x in range(16):
            corner = (x in (0, 15)) and (y in (0, 15))
            if corner: continue
            edge = x in (0, 15) or y in (0, 15)
            im.putpixel((x, y), (mix(d[:3], (0, 0, 0), 0.2) if edge else bg))
    for i in range(1, 15):  # bevel: light top-left, dark bottom-right
        im.putpixel((i, 1), mix(bg[:3], l[:3], 0.25)); im.putpixel((1, i), mix(bg[:3], l[:3], 0.25))
    im.alpha_composite(glyph(name, school, 16, 2))
    return im

# ---------- mob effects (18x18, no frame) ----------
EFFECTS = {'scorched': ('firebolt', 'ember'), 'chilled': ('frost_bolt', 'frost'), 'charged': ('spark', 'storm'),
           'rooted': ('entangle', 'verdant'), 'stunned': ('ice_wall', 'frost'), 'silenced': ('silence', 'echo')}
def effect_icon(glyph_name, school):
    g = glyph(glyph_name, school, 18, 3)
    o = Image.new('RGBA', (18, 18), (0, 0, 0, 0))
    dark = (20, 16, 28, 255)
    for y in range(18):
        for x in range(18):
            if g.getpixel((x, y))[3] == 0 and any(0 <= x+dx < 18 and 0 <= y+dy < 18 and g.getpixel((x+dx, y+dy))[3] for dx, dy in ((1,0),(-1,0),(0,1),(0,-1))):
                o.putpixel((x, y), dark)
    o.alpha_composite(g); return o

# ---------- orbs ----------
def orb(school):
    d, m, l, _ = SCHOOLS[school]; w = mix(l[:3], (255, 255, 255), 0.7)
    im = Image.new('RGBA', (16, 16), (0, 0, 0, 0))
    for y in range(16):
        for x in range(16):
            r = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            if r < 2.2: c = w
            elif r < 3.6: c = l
            elif r < 4.8: c = m
            elif r < 5.6: c = d[:3] + (200,)
            elif r < 6.6: c = m[:3] + (90,)
            else: continue
            im.putpixel((x, y), c)
    im.putpixel((6, 6), (255, 255, 255, 255))
    return im

# ---------- robes (grayscale base for dye + gold/amethyst overlay) ----------
GR = {'o': (60, 60, 60, 255), 'd': (150, 150, 150, 255), 'm': (200, 200, 200, 255), 'h': (245, 245, 245, 255)}
TRIM = {'y': (232, 186, 74, 255), 'Y': (176, 128, 40, 255), 'a': (200, 150, 250, 255)}
ROBES = {
 'mage_hood': ["................",".....oooooo.....","....ohhhhhmo....","...ohhmmmmmmo...","..ohmmmmmmmmdo..","..ohmooooooodo..","..ohmo....omdo..","..ohmo....omdo..","..ohmmo..ommdo..","...ommmooommo...","...ommmaammmo...","....oyyyyyyo....","................","................","................","................"],
 'mage_robe': ["................","...ooo....ooo...","..ohhmo..ommdo..",".ohhmmmooommmdo.",".ohmmmmyYmmmmdo.",".ommmmmyammmmmo.","..oommmyYmmmoo..","...ommmyYmmmo...","...ommmyYmmmo...","...ommmyYmmmo...","..ommmmyYmmmmo..","..ommmmyYmmmmo..","..oyyyyyyyyyyo..","...oooooooooo...","................","................"],
 'mage_leggings': ["................","...oooooooooo...","...oyyyyayyyo...","...ohmmmmmmdo...","...ohmmmmmmdo...","...ohmmoommdo...","...ohmo..omdo...","...ohmo..omdo...","...ohmo..omdo...","...ohmo..omdo...","...oyYo..oyYo...","...oooo..oooo...","................","................","................","................"],
 'mage_boots': ["................","................","................","...oooo..oooo...","...ohmo..ohmo...","...ohmo..ohmo...","...ohmo..ohmo...","...ohmo..ohmo...","..ohmmo.ohmmo...",".ohmmmoohmmmo...",".oyyyYooyyyYo...",".oooooooooooo...","................","................","................","................"],
}
def robe(name):
    base = sprite(ROBES[name], GR); over = sprite(ROBES[name], TRIM)
    # trim pixels must stay white in the dyed layer so the overlay sits on top cleanly
    return base, over

# worn layers (64x32)
def box(u, v, w, h, d):
    return {'top': (u+d, v, u+d+w, v+d), 'bottom': (u+d+w, v, u+d+2*w, v+d), 'right': (u, v+d, u+d, v+d+h),
            'front': (u+d, v+d, u+d+w, v+d+h), 'left': (u+d+w, v+d, u+2*d+w, v+d+h), 'back': (u+2*d+w, v+d, u+2*d+2*w, v+d+h)}
SIDES = ('right', 'front', 'left', 'back')
HEAD, BODY, ARM, LEG = box(0, 0, 8, 8, 8), box(16, 16, 8, 12, 4), box(40, 16, 4, 12, 4), box(0, 16, 4, 12, 4)
def fill(im, rect, fn, rows=None):
    x0, y0, x1, y1 = rect
    for y in range(y0, y1):
        if rows is not None and (y - y0) not in rows: continue
        for x in range(x0, x1):
            c = fn(x, y, y - y0)
            if c: im.putpixel((x, y), c)
def cloth(x, y, r=0):
    return GR['h'] if (x * 7 + y * 3) % 11 == 0 else GR['m'] if (x + y) % 5 else GR['d']
GOLD, GOLD2, AME = TRIM['y'], TRIM['Y'], TRIM['a']
def worn_robe():
    base = Image.new('RGBA', (64, 32)); over = Image.new('RGBA', (64, 32))
    # hood: covers head top and sides, open face (front rows 2..7 cols 1..6 left clear)
    fill(base, HEAD['top'], lambda x, y, r: cloth(x, y))
    for s in SIDES:
        x0 = HEAD[s][0]
        fill(base, HEAD[s], lambda x, y, r, s=s, x0=x0: None if (s == 'front' and 2 <= r <= 7 and 1 <= x - x0 <= 6) else (GR['d'] if r == 7 else cloth(x, y)))
    fill(over, HEAD['front'], lambda x, y, r: GOLD if r == 1 and 1 <= x - 8 <= 6 else None)
    # robe: body + arms, gold hem and cuffs, gold placket with amethyst clasp
    for part in (BODY, ARM):
        for name, rect in part.items(): fill(base, rect, lambda x, y, r: cloth(x, y))
        for s in SIDES:
            fill(over, part[s], lambda x, y, r: GOLD if r == 11 else (GOLD2 if r == 10 else None), rows=range(10, 12))
    fx0 = BODY['front'][0]
    fill(over, BODY['front'], lambda x, y, r: (AME if r == 2 else GOLD) if 3 <= x - fx0 <= 4 else None)
    # boots on the legs (lower 4 rows)
    for s in SIDES:
        fill(base, LEG[s], lambda x, y, r: GR['d'] if r == 11 else cloth(x, y), rows=range(8, 12))
        fill(over, LEG[s], lambda x, y, r: GOLD, rows=range(8, 9))
    fill(base, LEG['bottom'], lambda x, y, r: GR['o'])
    return base, over
def worn_leggings():
    base = Image.new('RGBA', (64, 32)); over = Image.new('RGBA', (64, 32))
    for name, rect in LEG.items(): fill(base, rect, lambda x, y, r: cloth(x, y))
    for s in SIDES:
        fill(base, BODY[s], lambda x, y, r: cloth(x, y), rows=range(8, 12))
        fill(over, BODY[s], lambda x, y, r: GOLD, rows=range(8, 9))
    fill(base, BODY['bottom'], lambda x, y, r: cloth(x, y))
    return base, over

# ---------- GUI ----------
def gui_panel():
    im = Image.new('RGBA', (256, 256), (0, 0, 0, 0))
    W, H = 176, 166
    bg, hi, sh, ol = (198, 198, 198, 255), (255, 255, 255, 255), (85, 85, 85, 255), (0, 0, 0, 255)
    for y in range(H):
        for x in range(W):
            corner = (x < 2 or x > W - 3) and (y < 2 or y > H - 3)
            if corner and not ((x in (1, W-2)) and (y in (1, H-2))): continue
            if x == 0 or y == 0 or x == W-1 or y == H-1: c = ol
            elif x <= 2 or y <= 2: c = hi
            elif x >= W-3 or y >= H-3: c = sh
            else: c = bg
            im.putpixel((x, y), c)
    # purple runner under the title
    for y in range(4, 16):
        for x in range(4, W - 4):
            im.putpixel((x, y), (186, 168, 214, 255) if y not in (4, 15) else (150, 120, 190, 255))
    def slot(x, y, big=False):
        s = 26 if big else 18
        for j in range(s):
            for i in range(s):
                c = (139, 139, 139, 255)
                if i == 0 or j == 0: c = (55, 55, 55, 255)
                if i == s-1 or j == s-1: c = (255, 255, 255, 255)
                im.putpixel((x + i, y + j), c)
    for sx in (26, 75, 99): slot(sx, 46)
    slot(140, 42, True)
    # plus sign between wand and reagents, arrow to result
    for i in range(-3, 4):
        im.putpixel((60 + i, 54), (90, 90, 90, 255)); im.putpixel((60, 54 + i), (90, 90, 90, 255))
    for i in range(14):
        for j in range(-1, 2): im.putpixel((121 + i, 54 + j), (90, 90, 90, 255))
    for k in range(5):
        for j in range(-k, k + 1): im.putpixel((139 - k, 54 + j), (90, 90, 90, 255)) if 139 - k >= 134 else None
    # rune dots
    for x, y in ((10, 40), (12, 60), (165, 30), (160, 70), (40, 72), (115, 30)):
        im.putpixel((x, y), (150, 110, 210, 255))
    # inventory slots
    for r in range(3):
        for c in range(9): slot(7 + c * 18, 83 + r * 18)
    for c in range(9): slot(7 + c * 18, 141)
    return im

def blank_page():
    p = {'o': C(74, 52, 34), 'R': C(150, 112, 70), 'r': C(222, 196, 148), 'D': C(186, 150, 100), 'w': C(244, 232, 204), 'm': C(214, 196, 160)}
    return sprite(PAGE, p)

def conjured_ice():
    im = Image.new('RGBA', (16, 16))
    for y in range(16):
        for x in range(16):
            v = (x * 5 + y * 3) % 7
            c = (176, 214, 246) if v < 3 else (150, 194, 238) if v < 6 else (206, 232, 252)
            if x in (0, 15) or y in (0, 15): c = (120, 168, 226)
            im.putpixel((x, y), c + (255,))
    for x, y in ((7, 4), (8, 4), (4, 7), (11, 8), (7, 11), (8, 11), (6, 6), (9, 9), (9, 6), (6, 9)):
        im.putpixel((x, y), (236, 246, 255, 255))
    return im

def main():
    for k, v in WANDS.items(): out(f'item/{k}.png', v)
    for s in SCHOOLS:
        out(f'item/{s}_spell_page.png', page(s)); out(f'item/{s}_orb.png', orb(s))
    out('item/spell_page.png', blank_page())
    out('block/arcane_table_top.png', table_top()); out('block/arcane_table_side.png', table_side())
    out('block/conjured_ice.png', conjured_ice())
    strip = Image.new('RGBA', (27, 9)); strip.alpha_composite(mana(), (0, 0))
    half = mana(); emp = mana(True)
    for y in range(9):
        for x in range(9):
            if x >= 5 and half.getpixel((x, y))[3]: half.putpixel((x, y), emp.getpixel((x, y)))
    strip.alpha_composite(half, (9, 0)); strip.alpha_composite(emp, (18, 0))
    out('gui/mana.png', strip)
    for n in G: out(f'gui/spell/{n}.png', spell_icon(n))
    for n, (g, s) in EFFECTS.items(): out(f'mob_effect/{n}.png', effect_icon(g, s))
    for n in ROBES:
        b, o = robe(n); out(f'item/{n}.png', b); out(f'item/{n}_overlay.png', o)
    b, o = worn_robe(); out('entity/equipment/humanoid/mage.png', b); out('entity/equipment/humanoid/mage_overlay.png', o)
    b, o = worn_leggings(); out('entity/equipment/humanoid_leggings/mage.png', b); out('entity/equipment/humanoid_leggings/mage_overlay.png', o)
    out('gui/container/arcane_table.png', gui_panel())
    print('textures written')

if __name__ == '__main__':
    main()
