#!/usr/bin/env python3
"""Generate deterministic, set-specific 64x32 fitted-armor atlases."""
from pathlib import Path
from PIL import Image, ImageDraw

OUT = Path("src/main/resources/assets/aetherium_3d_equipment/textures/models/armor")
OUT.mkdir(parents=True, exist_ok=True)

SETS = {
    "trono": ((20, 23, 39), (184, 145, 63), (250, 224, 150), (90, 112, 154)),
    "dragon": ((48, 14, 19), (174, 43, 34), (244, 174, 75), (90, 24, 25)),
    "abismo": ((19, 17, 39), (104, 78, 164), (205, 190, 245), (49, 38, 91)),
    "jade": ((13, 39, 35), (45, 139, 105), (190, 226, 170), (31, 83, 75)),
    "coloso": ((35, 39, 47), (111, 125, 139), (222, 194, 133), (70, 79, 90)),
    "legacy": ((48, 52, 59), (145, 151, 160), (220, 224, 230), (84, 91, 101)),
}

def make_atlas(name, palette):
    base, metal, highlight, shadow = palette
    scale = 4
    im = Image.new("RGBA", (64*scale, 32*scale), (0, 0, 0, 0))
    d = ImageDraw.Draw(im)
    def box(coords, color, outline=None, width=1):
        coords = tuple(int(v*scale) for v in coords)
        d.rectangle(coords, fill=(*color, 255), outline=((*outline,255) if outline else None), width=width*scale)
    # Distinct dark forged base with subtle horizontal tempering bands.
    box((0,0,63,31), base)
    for y in range(1,32,4):
        box((0,y,63,y), tuple(min(255,int(c*1.16)) for c in base))
    # Segmented plate fields and raised metallic seams.
    for x in (1, 15, 16, 31, 32, 47, 48, 62):
        box((x,1,x,30), shadow)
    for y in (1, 8, 16, 24, 30):
        box((1,y,62,y), metal)
    box((2,2,13,6), shadow)
    box((18,2,29,6), shadow)
    box((34,2,45,6), shadow)
    box((50,2,61,6), shadow)
    # Repeating rivets, bevels and fine inlay.
    for x in range(3,63,4):
        box((x,2,x,2), highlight)
        box((x,29,x,29), highlight)
    for x in (2,14,18,30,34,46,50,61):
        box((x,10,x,22), metal)
    # Heraldic centerpiece with a different sigil per dynasty.
    cx, cy = 32, 15
    box((cx-5,cy-7,cx+5,cy+7), shadow)
    box((cx-4,cy-6,cx+4,cy+6), metal)
    box((cx-2,cy-4,cx+2,cy+4), base)
    if name == "trono":
        # Crown + celestial star
        box((28,10,36,10), highlight); box((29,8,29,11), highlight)
        box((32,7,32,11), highlight); box((35,8,35,11), highlight)
        box((31,13,33,17), highlight); box((29,15,35,15), highlight)
    elif name == "dragon":
        # Coiled dragon spine and ember eyes
        for i in range(5):
            box((29+i,10+i,30+i,11+i), highlight)
        box((28,12,29,13), metal); box((35,17,36,18), metal)
        box((30,20,34,20), highlight)
    elif name == "abismo":
        # Rift / eclipse
        box((31,8,33,21), highlight); box((28,14,36,16), highlight)
        box((29,11,29,12), metal); box((35,18,35,19), metal)
    elif name == "jade":
        # Jade leaf / mountain crest
        box((31,9,33,20), highlight); box((28,13,35,14), highlight)
        box((29,17,34,18), metal); box((30,21,34,21), highlight)
    elif name == "coloso":
        # Heavy titan rune
        box((29,9,35,10), highlight); box((31,10,33,20), metal)
        box((28,14,36,16), highlight); box((29,20,35,21), highlight)
    else:
        box((31,10,33,20), highlight); box((28,14,36,16), highlight)
    # Small signature marks at atlas corners and bright edge highlights.
    for x in (5, 11, 21, 27, 37, 43, 53, 59):
        box((x,25,x+1,26), highlight)
    box((0,0,63,0), highlight)
    box((0,31,63,31), shadow)
    im.resize((64,32), Image.Resampling.LANCZOS).save(OUT / f"{name}_layer_1.png", optimize=True)

for key, colors in SETS.items():
    make_atlas(key, colors)
print(f"Generated {len(SETS)} armor atlases in {OUT}")
