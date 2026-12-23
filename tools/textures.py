"""Generates the placeholder textures (blocks, animated portals, keys) and the mod icon.
Pure standard library, no Pillow needed. Usage: python3 tools/textures.py
"""
import zlib, struct, os, random, math, json
ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'waterstone', 'textures')

def png(path, w, h, pixels):
    """pixels: list of rows of (r,g,b,a)"""
    raw = b''.join(b'\x00' + b''.join(struct.pack('BBBB', *p) for p in row) for row in pixels)
    def chunk(t, d): return struct.pack('>I', len(d)) + t + d + struct.pack('>I', zlib.crc32(t + d) & 0xffffffff)
    data = b'\x89PNG\r\n\x1a\n' + chunk(b'IHDR', struct.pack('>IIBBBBB', w, h, 8, 6, 0, 0, 0)) + chunk(b'IDAT', zlib.compress(raw, 9)) + chunk(b'IEND', b'')
    os.makedirs(os.path.dirname(path), exist_ok=True)
    open(path, 'wb').write(data)

def clamp(v): return max(0, min(255, int(v)))
def mix(c1, c2, t): return tuple(clamp(a + (b - a) * t) for a, b in zip(c1, c2))

def value_noise(seed, size=16, cell=4):
    rnd = random.Random(seed)
    g = [[rnd.random() for _ in range(size // cell + 1)] for _ in range(size // cell + 1)]
    def at(x, y):
        gx, gy = x / cell, y / cell
        x0, y0 = int(gx) % (size // cell), int(gy) % (size // cell)
        x1, y1 = (x0 + 1) % (size // cell), (y0 + 1) % (size // cell)
        tx, ty = gx - int(gx), gy - int(gy)
        tx, ty = tx * tx * (3 - 2 * tx), ty * ty * (3 - 2 * ty)
        a = g[y0][x0] + (g[y0][x1] - g[y0][x0]) * tx
        b = g[y1][x0] + (g[y1][x1] - g[y1][x0]) * tx
        return a + (b - a) * ty
    return at

def stone(seed, dark, light, speck=None, speck_chance=0.0):
    rnd = random.Random(seed)
    n1, n2 = value_noise(seed, cell=8), value_noise(seed + 1, cell=4)
    rows = []
    for y in range(16):
        row = []
        for x in range(16):
            t = 0.55 * n1(x, y) + 0.35 * n2(x, y) + 0.1 * rnd.random()
            c = mix(dark, light, t)
            if speck and rnd.random() < speck_chance:
                c = speck
            row.append(c + (255,))
        rows.append(row)
    return rows

def bricks(seed, mortar, dark, light):
    base = stone(seed, dark, light)
    for y in range(16):
        for x in range(16):
            row_off = 0 if (y // 4) % 2 == 0 else 4
            if y % 4 == 3 or (x + row_off) % 8 == 7:
                base[y][x] = mortar + (255,)
            elif y % 4 == 0 or (x + row_off) % 8 == 0:
                r, g, b, a = base[y][x]
                base[y][x] = (clamp(r * 1.12), clamp(g * 1.12), clamp(b * 1.12), a)
    return base

def polished(seed, edge, dark, light):
    base = stone(seed, dark, light)
    for y in range(16):
        for x in range(16):
            if x in (0, 15) or y in (0, 15):
                base[y][x] = edge + (255,)
            elif x in (1, 14) or y in (1, 14):
                r, g, b, a = base[y][x]
                base[y][x] = (clamp(r * 1.1), clamp(g * 1.1), clamp(b * 1.1), a)
    return base

def glass(seed, tint, edge):
    rnd = random.Random(seed)
    rows = []
    for y in range(16):
        row = []
        for x in range(16):
            if x in (0, 15) or y in (0, 15):
                row.append(edge + (230,))
            elif (x - y) in (3, 4) and 3 < x < 13:
                row.append((235, 255, 255, 170))   # highlight streak
            else:
                a = 110 + int(rnd.random() * 30)
                row.append(tint + (a,))
        rows.append(row)
    return rows

def crystal(seed):
    rnd = random.Random(seed)
    n = value_noise(seed, cell=4)
    rows = []
    for y in range(16):
        row = []
        for x in range(16):
            facet = ((x * 3 + y * 5) // 7 + (x // 4) + (y // 5)) % 3
            base = [(70, 190, 120), (120, 235, 160), (40, 140, 95)][facet]
            c = mix(base, (220, 255, 230), max(0.0, n(x, y) - 0.6) * 1.8)
            if rnd.random() < 0.05:
                c = (240, 255, 245)
            row.append(c + (255,))
        rows.append(row)
    return rows

def portal(seed, c_dark, c_light, frames=16, alpha=190):
    rows = []
    for f in range(frames):
        phase = f / frames * 2 * math.pi
        for y in range(16):
            row = []
            for x in range(16):
                cx, cy = x - 7.5, y - 7.5
                r = math.hypot(cx, cy)
                ang = math.atan2(cy, cx)
                v = 0.5 + 0.25 * math.sin(ang * 3 + r * 0.9 - phase) + 0.25 * math.sin(x * 0.7 + y * 0.4 + phase * 2)
                c = mix(c_dark, c_light, v)
                row.append(c + (alpha,))
            rows.append(row)
    return rows

def key(blade, bow, gem):
    # 16x16 diagonal key: bow (ring) top-left, blade to bottom-right with two teeth.
    img = [[(0, 0, 0, 0) for _ in range(16)] for _ in range(16)]
    def put(x, y, c):
        if 0 <= x < 16 and 0 <= y < 16: img[y][x] = c + (255,)
    for y in range(16):
        for x in range(16):
            d = math.hypot(x - 4, y - 4)
            if 2.2 <= d <= 3.6: put(x, y, bow)
            if d < 2.2: put(x, y, gem)
    for i in range(6, 15):
        put(i, i, blade); put(i - 1, i, mix(blade, (0, 0, 0), 0.3))
    for (x, y) in ((11, 13), (11, 14), (13, 15), (12, 15)):
        put(x, y, blade)
    return img

blocks = {
    'island_stone': stone(1, (104, 132, 156), (170, 196, 214), speck=(214, 236, 245), speck_chance=0.04),
    'island_stone_bricks': bricks(2, (78, 98, 118), (120, 148, 170), (176, 202, 220)),
    'sea_glass': glass(3, (90, 210, 200), (170, 245, 235)),
    'quartzite': stone(4, (200, 186, 182), (238, 230, 226), speck=(250, 212, 214), speck_chance=0.06),
    'polished_quartzite': polished(5, (182, 168, 166), (220, 210, 206), (244, 238, 234)),
    'cave_crystal': crystal(6),
}
for name, px in blocks.items():
    png(f'{OUT}/block/{name}.png', 16, 16, px)

for name, dark, light in (('sky_sea_portal', (10, 90, 170), (120, 240, 255)), ('stone_reach_portal', (70, 64, 60), (214, 196, 150))):
    px = portal(7, dark, light)
    png(f'{OUT}/block/{name}.png', 16, 16 * 16, px)
    with open(f'{OUT}/block/{name}.png.mcmeta', 'w') as f:
        json.dump({"animation": {"frametime": 2, "interpolate": True}}, f, indent=2); f.write('\n')

png(f'{OUT}/item/tide_key.png', 16, 16, key((90, 200, 210), (40, 120, 160), (180, 255, 250)))
png(f'{OUT}/item/stone_key.png', 16, 16, key((150, 150, 156), (90, 88, 92), (190, 120, 230)))

# 128x128 mod icon: sky/sea on the left, stone on the right, a floating island in the middle.
icon = []
for y in range(128):
    row = []
    for x in range(128):
        if x + y * 0.3 < 70:
            c = mix((130, 215, 255), (30, 90, 200), y / 128) if y < 80 else mix((40, 120, 210), (10, 50, 120), (y - 80) / 48)
        else:
            c = mix((150, 156, 166), (80, 84, 92), y / 128)
        dx, dy = (x - 64) / 34, (y - 52) / 14
        if dx * dx + dy * dy < 1 and y >= 46:
            c = (96, 168, 72) if y < 52 else (120, 148, 170)
        row.append(c + (255,))
    icon.append(row)
png(os.path.join(ROOT, 'src', 'main', 'resources', 'assets', 'waterstone', 'icon.png'), 128, 128, icon)
print('textures ok')
