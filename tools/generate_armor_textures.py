#!/usr/bin/env python3
"""Generate deterministic, high-contrast 64x32 armor atlases for AETHERIUM.

Uses only Python's standard library so GitHub Actions and clean build machines
can reproduce the textures without downloads or binary assets in Git history.
"""
from pathlib import Path
import struct
import zlib

OUT = Path("src/main/resources/assets/aetherium_3d_equipment/textures/models/armor")
SIZE = (64, 32)
SETS = {
    "trono":   ((27, 20, 12), (214, 174, 74), (255, 232, 157), (101, 76, 36), (247, 244, 222), 0),
    "dragon":  ((48, 12, 13), (184, 49, 34), (255, 157, 77), (91, 24, 20), (245, 207, 133), 1),
    "abismo":  ((19, 15, 39), (111, 78, 173), (194, 159, 255), (48, 34, 83), (202, 218, 255), 2),
    "jade":    ((10, 42, 34), (47, 151, 111), (151, 235, 183), (25, 83, 68), (226, 211, 151), 3),
    "coloso":  ((35, 40, 48), (117, 130, 145), (218, 224, 229), (69, 76, 88), (190, 145, 79), 4),
}

def blend(a, b, t):
    return tuple(round(x * (1-t) + y*t) for x, y in zip(a, b))

def make_atlas(name, colors):
    base, metal, shine, shadow, accent, motif = colors
    pixels = [[(0, 0, 0, 0) for _ in range(SIZE[0])] for _ in range(SIZE[1])]
    for y in range(32):
        for x in range(64):
            # Four related material panels: torso, trim, limb plates and greaves.
            panel = 0 if x < 32 else 1
            t = (y / 31) * 0.17 + (0.09 if (x // 8 + y // 4) % 2 else 0)
            c = blend(base, metal if panel == 0 else shadow, min(t, 0.28))
            # Fine hammered-metal grain, restrained so it reads at Minecraft scale.
            if (x * 13 + y * 7 + motif * 11) % 19 == 0:
                c = blend(c, shine, 0.28)
            # Reinforced panel seams and engraved double borders.
            if x in (1, 2, 29, 30, 33, 34, 61, 62) or y in (1, 2, 29, 30):
                c = metal
            if x in (0, 31, 32, 63) or y in (0, 31):
                c = shadow
            # Narrow highlight along the inner edge of each plate.
            if x in (3, 28, 35, 60) or y in (3, 28):
                c = blend(metal, shine, 0.55)
            # Central engraved crest, repeated on each half for visible armor faces.
            cx = 16 if x < 32 else 48
            dx, dy = abs(x-cx), abs(y-15)
            crest = (dx <= 1 and dy <= 7) or (dy <= 1 and dx <= 6)
            crest |= (dx == dy // 2 and dy in range(4, 13))
            if crest:
                c = accent
            if (dx <= 1 and dy <= 1):
                c = shine
            # Distinct heraldic geometry per armor lineage.
            if motif == 0 and ((dx == 4 and dy in (5, 6, 7)) or (dy == 9 and dx <= 3)):
                c = shine
            elif motif == 1 and ((dx in (3, 4) and dy in range(3, 11)) or (dy == 11 and dx <= 4)):
                c = accent
            elif motif == 2 and ((dx == 5 and dy in range(4, 12)) or (dx == 4 and dy in range(5, 11))):
                c = shine
            elif motif == 3 and ((dx in (3, 4) and dy in range(5, 10)) or (dy in (4, 10) and dx <= 4)):
                c = accent
            elif motif == 4 and ((dx <= 5 and dy in (4, 10)) or (dx in (4, 5) and dy in range(4, 11))):
                c = shine
            pixels[y][x] = (*c, 255)
    return pixels

def write_png(path, pixels):
    width, height = SIZE
    raw = b"".join(b"\x00" + b"".join(bytes(px) for px in row) for row in pixels)
    def chunk(kind, data):
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data) & 0xffffffff)
    png = (b"\x89PNG\r\n\x1a\n"
           + chunk(b"IHDR", struct.pack(">IIBBBBB", width, height, 8, 6, 0, 0, 0))
           + chunk(b"IDAT", zlib.compress(raw, 9))
           + chunk(b"IEND", b""))
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(png)

def main():
    for name, colors in SETS.items():
        write_png(OUT / f"{name}_layer_1.png", make_atlas(name, colors))
        print(f"generated {name}_layer_1.png")
    print(f"Generated {len(SETS)} armor atlases in {OUT}")

if __name__ == "__main__":
    main()
