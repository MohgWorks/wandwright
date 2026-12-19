import sys,math; sys.path.insert(0, __import__('os').path.dirname(__file__))
from px import *
from PIL import Image, ImageDraw, ImageFont
OUT='/mnt/project-files/designs/spellwright/'
WAND=[
"................",
"...........oo...",
"..........ohGo..",
".........ohGGgo.",
"........obGGggo.",
".......obBbgoo..",
"......osBbbo....",
".....osSoo......",
"....osSo........",
"...osSo.........",
"..osSo..........",
".osSo...........",
"obSo............",
"oBbo............",
".oo.............",
"................",
]
def W(sh,band,gem,out=None):
    s,S=sh; b,B=band; g,G,h=gem
    p={'s':s,'S':S,'b':b,'B':B,'g':g,'G':G,'h':h,'o':out or tuple(int(c*0.45) for c in s[:3])+(255,)}
    return sprite(WAND,p)
C=lambda *v:tuple(v)+(255,)
AME=(C(110,60,170),C(170,110,230),C(236,210,255))
WANDS={
 'apprentice_wand':W((C(104,74,44),C(150,110,66)),(C(86,60,36),C(122,88,52)),AME),
 'adept_wand':W((C(70,52,40),C(108,82,60)),(C(176,92,58),C(226,140,96)),AME),
 'master_wand':W((C(60,44,64),C(96,72,104)),(C(200,150,40),C(250,214,90)),(C(40,96,190),C(84,150,240),C(214,236,255))),
 'archmage_wand':W((C(46,40,44),C(78,70,76)),(C(70,62,66),C(120,110,116)),(C(14,88,100),C(36,160,170),C(190,250,240)),out=C(20,16,20)),
}
SCHOOLS={ # name: (dark, mid, light, glyph)
 'ember':(C(150,48,20),C(232,112,36),C(255,200,90),["..x..",".xx..",".xxx.","xx.xx",".xxx."]),
 'frost':(C(40,100,170),C(120,190,240),C(220,244,255),["x.x.x",".xxx.","xxxxx",".xxx.","x.x.x"]),
 'storm':(C(150,110,20),C(240,200,60),C(255,248,170),["..xx.",".xx..","xxxx.","..xx.",".xx.."]),
 'verdant':(C(40,110,40),C(100,190,70),C(200,240,150),["...xx","..xxx",".xxx.","xxx..","x...."]),
 'ender':(C(80,30,120),C(170,80,220),C(236,190,255),[".....",".xxx.","xx.xx",".xxx.","....."]),
 'echo':(C(10,70,84),C(30,150,160),C(170,250,240),[".xxx.","x...x","x.x.x","x...x",".xxx."]),
}
PAGE=[
"................",
"..oooooooooooo..",
".oRrrrrrrrrrrRo.",
".oRDDDDDDDDDDRo.",
"..owwwwwwwwwmo..",
"..owwwwwwwwwmo..",
"..owwwwwwwwwmo..",
"..owwwwwwwwwmo..",
"..owwwwwwwwwmo..",
"..owwwwwwwwwmo..",
"..owwwwwwwwwmo..",
"..owwwwwwwwwmo..",
".oRrrrrrrrrrrRo.",
".oRDDDDDDDDDDRo.",
"..oooooooooooo..",
"................",
]
def page(school):
    d,m,l,g=SCHOOLS[school]
    p={'o':C(74,52,34),'R':C(150,112,70),'r':C(222,196,148),'D':C(186,150,100),'w':C(244,232,204),'m':C(214,196,160)}
    im=sprite(PAGE,p)
    for y,row in enumerate(g):
        for x,ch in enumerate(row):
            if ch=='x': im.putpixel((5+x,6+y), m)
    # glyph shading: top-left light, bottom-right dark
    for y,row in enumerate(g):
        for x,ch in enumerate(row):
            if ch=='x':
                if y==0 or g[y-1][x]!='x': im.putpixel((5+x,6+y), l)
                elif y==4 or g[y+1][x]!='x': im.putpixel((5+x,6+y), d)
    return im
def table_top():
    im=Image.new('RGBA',(16,16),C(58,38,28))
    cl=[C(66,34,96),C(88,48,124),C(110,64,150)]
    for y in range(1,15):
        for x in range(1,15): im.putpixel((x,y),cl[1])
    for i in range(1,15):
        im.putpixel((i,1),C(220,176,70)); im.putpixel((1,i),C(220,176,70))
        im.putpixel((i,14),C(160,118,40)); im.putpixel((14,i),C(160,118,40))
    for a in range(0,360,8):
        x=round(7.5+4.6*math.cos(math.radians(a))); y=round(7.5+4.6*math.sin(math.radians(a)))
        im.putpixel((x,y),C(190,140,240))
    for x,y in [(7,4),(8,4),(4,7),(4,8),(11,7),(11,8),(7,11),(8,11)]: im.putpixel((x,y),C(236,210,255))
    for x,y in [(7,7),(8,8)]: im.putpixel((x,y),C(236,210,255))
    for x,y in [(8,7),(7,8)]: im.putpixel((x,y),cl[2])
    return im
def table_side():
    im=Image.new('RGBA',(16,16))
    pl=[C(52,34,24),C(72,48,32),C(92,62,40),C(110,76,50)]
    for y in range(16):
        for x in range(16):
            c=pl[2] if (y//4)%2==0 else pl[1]
            if y%4==3: c=pl[0]
            if y%4==0: c=pl[3]
            im.putpixel((x,y),c)
    for x in range(16):  # cloth runner hanging over the top
        for y in range(0,5):
            im.putpixel((x,y),C(88,48,124) if y<4 else C(66,34,96))
        im.putpixel((x,0),C(110,64,150))
    for x in range(16): im.putpixel((x,4),C(220,176,70) if x%2==0 else C(160,118,40))
    for x,y in [(7,6),(8,6),(6,7),(9,7),(7,8),(8,8)]: im.putpixel((x,y),C(170,110,230))  # amethyst inlay
    im.putpixel((7,7),C(236,210,255)); im.putpixel((8,7),C(110,60,170))
    for y in range(9,16):
        for x in (1,14): im.putpixel((x,y),pl[0])
    return im
MANA=[ # 9x9 hud crystal
"....o....",
"...ohGo..",
"..ohGGgo.",
".ohGGGgo.",
"ohGGGGggo",
".oGGGggo.",
"..oGggo..",
"...ogo...",
"....o....",
]
def mana(empty=False):
    p={'o':C(40,20,64),'h':C(236,210,255),'G':C(170,110,230),'g':C(110,60,170)}
    if empty: p={'o':C(40,20,64),'h':C(70,56,86),'G':C(56,44,70),'g':C(44,34,56)}
    return sprite(MANA,p,9)
if __name__=='__main__':
    T=OUT+'textures/'
    for k,v in WANDS.items(): v.save(T+f'item/{k}.png')
    for s in SCHOOLS: page(s).save(T+f'item/{s}_spell_page.png')
    table_top().save(T+'block/arcane_table_top.png'); table_side().save(T+'block/arcane_table_side.png')
    mana().save(T+'item/hud_mana_full.png'); mana(True).save(T+'item/hud_mana_empty.png')
    print('ok')
