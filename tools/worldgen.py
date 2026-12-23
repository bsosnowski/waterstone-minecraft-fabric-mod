"""Generates the hand-tuned worldgen JSON of Water & Stone (dimensions, noise, density functions,
material rules, biomes, features and biome tags) into src/main/resources/data.

Usage: python3 tools/worldgen.py

Two vanilla files are used as a base (overworld dimension type, amplified noise settings). They are
downloaded once from misode/mcmeta (tag <MC version>-data) into build/vanilla-data.
"""
import json, copy, os, sys, shutil, urllib.request

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
OUT = os.path.join(ROOT, 'src', 'main', 'resources', 'data')
MC_VERSION = '26.4.1'
V = os.path.join(ROOT, 'build', 'vanilla-data')
MCMETA = f'https://raw.githubusercontent.com/misode/mcmeta/{MC_VERSION}-data/'
NS = 'waterstone'

def load(p):
    if not os.path.exists(p):
        rel = os.path.relpath(p, V).replace(os.sep, '/')
        if not rel.startswith('data/'):
            rel = 'data/minecraft/' + rel
        os.makedirs(os.path.dirname(p), exist_ok=True)
        with urllib.request.urlopen(MCMETA + rel) as r, open(p, 'wb') as f:
            f.write(r.read())
    with open(p) as f: return json.load(f)

# Everything under these directories is generated: wipe them so removed files don't linger.
for d in ('dimension', 'dimension_type', 'worldgen'):
    shutil.rmtree(os.path.join(OUT, NS, d), ignore_errors=True)

def w(rel, obj):
    p = os.path.join(OUT, rel)
    os.makedirs(os.path.dirname(p), exist_ok=True)
    with open(p, 'w') as f:
        json.dump(obj, f, indent=2); f.write('\n')

def grad(axis_from, axis_to, v_from, v_to):
    return {"type": "minecraft:gradient", "axis": "y", "from_coordinate": axis_from, "from_value": float(v_from), "to_coordinate": axis_to, "to_value": float(v_to)}
def noise(n, xz=1.0, y=0.0):
    return {"type": "minecraft:noise", "noise": n, "xz_scale": xz, "y_scale": y}
def add(a, b): return {"type": "minecraft:add", "left": a, "right": b}
def sub(a, b): return {"type": "minecraft:sub", "left": a, "right": b}
def mul(a, b): return {"type": "minecraft:mul", "left": a, "right": b}
def clamp(i, lo, hi): return {"type": "minecraft:clamp", "input": i, "min": float(lo), "max": float(hi)}
def dabs(i): return {"type": "minecraft:abs", "input": i}
def dmax(a, b): return {"type": "minecraft:max", "left": a, "right": b}
def lerp(alpha, first, second): return {"type": "minecraft:lerp", "alpha": alpha, "first": first, "second": second}
def cache(i): return {"type": "minecraft:cache", "input": i}

# ---------------------------------------------------------------- dimension types
ov = load(f'{V}/dimension_type/overworld.json')
for k in ('minecraft:gameplay/nether_portal_spawns_piglin',):
    ov['attributes'].pop(k, None)

sky = copy.deepcopy(ov)
sky['attributes'].update({
    "minecraft:visual/sky_color": "#7fd8ff",
    "minecraft:visual/fog_color": "#bdefff",
    "minecraft:visual/cloud_color": "#e6ffffff",
    "minecraft:visual/cloud_height": 296.33,
})
w(f'{NS}/dimension_type/sky_sea.json', sky)

stone = copy.deepcopy(ov)
stone['attributes'].update({
    "minecraft:visual/sky_color": "#a7b1bf",
    "minecraft:visual/fog_color": "#a3abb5",
    "minecraft:visual/cloud_color": "#cc9aa3ad",
})
w(f'{NS}/dimension_type/stone_reach.json', stone)

# ---------------------------------------------------------------- Sky Sea noises & density functions
w(f'{NS}/worldgen/noise/sky_sea/seabed.json', {"base_amplitude": 1.0, "base_octave": -7, "octave_count": 3, "amplitude_modifiers": [1.0, 0.5, 0.25]})
w(f'{NS}/worldgen/noise/sky_sea/trench.json', {"base_amplitude": 1.0, "base_octave": -8, "octave_count": 2})
w(f'{NS}/worldgen/noise/sky_sea/archipelago.json', {"base_amplitude": 1.0, "base_octave": -9, "octave_count": 2})
w(f'{NS}/worldgen/noise/sky_sea/island_shape.json', {"base_amplitude": 1.0, "base_octave": -6, "octave_count": 3, "amplitude_modifiers": [1.0, 0.5, 0.25]})
w(f'{NS}/worldgen/noise/sky_sea/island_altitude.json', {"base_amplitude": 1.0, "base_octave": -7, "octave_count": 2})
w(f'{NS}/worldgen/noise/sky_sea/temperature.json', {"base_amplitude": 1.0, "base_octave": -8, "octave_count": 2})

DF = f'{NS}/worldgen/density_function/sky_sea'
# 1 where a trench runs (|noise| small), 0 elsewhere.
w(f'{DF}/trench.json', cache(clamp(mul(sub(0.05, dabs(noise(f'{NS}:sky_sea/trench'))), 20.0), 0, 1)))
# Seabed: density = (H(x,z) - y) / 16 with H = 30 + 14*n - 22*trench.
w(f'{DF}/seabed.json', add(grad(-64, 128, 4.0, -8.0),
                          add(1.875, add(mul(noise(f'{NS}:sky_sea/seabed'), 0.875), mul(f'{NS}:sky_sea/trench', -1.375)))))
# 0 inside archipelagos, down to -3 (no islands) over open sea.
w(f'{DF}/archipelago_mask.json', cache(mul(-3.0, clamp(mul(add(noise(f'{NS}:sky_sea/archipelago'), 0.1), -6.0), 0, 1))))
# Altitude of each island's centre plane: 120..210.
w(f'{DF}/island_altitude.json', cache(add(165.0, mul(45.0, noise(f'{NS}:sky_sea/island_altitude')))))
# Lens profile around the centre plane: falls off over ~12 blocks above (flat tops) and ~24 below (hanging bottoms).
w(f'{DF}/island_profile.json', mul(-1.0, {"type": "minecraft:square", "input": mul(2.0, {"type": "minecraft:half_negative",
    "input": mul(sub("minecraft:y", f'{NS}:sky_sea/island_altitude'), 1.0 / 24.0)})}))
# Floating islands = 3D blob noise + lens profile + archipelago mask.
w(f'{DF}/islands.json', add(add(noise(f'{NS}:sky_sea/island_shape', 1.0, 0.5), -0.1),
                            add(f'{NS}:sky_sea/island_profile', f'{NS}:sky_sea/archipelago_mask')))
w(f'{DF}/final_density.json', add(
    {"type": "minecraft:squeeze", "input": {
        "type": "minecraft:upscale",
        "input": mul({"type": "minecraft:blend_density", "input": dmax(f'{NS}:sky_sea/seabed', f'{NS}:sky_sea/islands')}, 0.64),
        "x": {"cell_size": 8, "mode": "interpolate_linear"},
        "y": {"cell_size": 4, "mode": "interpolate_linear"},
        "z": {"cell_size": 8, "mode": "interpolate_linear"}}},
    {"type": "minecraft:beardifier"}))
# Biome selection: depth 0 below ~y80, 1 above ~y110, so islands get their own biome.
w(f'{DF}/depth.json', grad(80, 110, 0.0, 1.0))
w(f'{DF}/temperature.json', noise(f'{NS}:sky_sea/temperature'))

w(f'{NS}/worldgen/noise_settings/sky_sea.json', {
    "default_fluid": "minecraft:water",
    "disable_mob_generation": False,
    "legacy_random_source": False,
    "material_rule": f"{NS}:sky_sea",
    "noise": {"height": 384, "min_y": -64},
    "noise_router": {
        "chunk_surface_level": 0.0,
        "continents": 0.0,
        "depth": f"{NS}:sky_sea/depth",
        "erosion": 0.0,
        "final_density": f"{NS}:sky_sea/final_density",
        "ridges": 0.0,
        "temperature": f"{NS}:sky_sea/temperature",
        "vegetation": 0.0,
    },
    "sea_level": 63,
    "spawn_target": [],
})

def block(b): return {"type": "minecraft:block", "result_state": b}
def cond(c, then): return {"type": "minecraft:condition", "if_true": c, "then_run": then}
def seq(*rules): return {"type": "minecraft:sequence", "sequence": list(rules)}
def biome_is(*b): return {"type": "minecraft:biome", "biome_is": list(b) if len(b) > 1 else b[0]}
def nthr(n, lo, hi=1.7976931348623157e308): return {"type": "minecraft:noise_threshold", "noise": n, "min_threshold": lo, "max_threshold": hi}
SURFACE_DEPTH = {"type": "minecraft:stone_depth", "add_surface_depth": True, "offset": 0, "secondary_depth_range": 0, "surface_type": "floor"}
DEEPSLATE = cond({"type": "minecraft:vertical_gradient", "false_at_and_above": {"absolute": 8}, "random_name": "minecraft:deepslate", "true_at_and_below": {"absolute": 0}}, block("minecraft:deepslate"))

w(f'{NS}/worldgen/material_rule/sky_sea.json', seq(
    "minecraft:bedrock_floor",
    cond(biome_is(f"{NS}:sky_sea_islands"), seq(
        cond("minecraft:on_floor", block("minecraft:grass_block")),
        cond(SURFACE_DEPTH, block("minecraft:dirt")),
        block(f"{NS}:island_stone"))),
    cond(SURFACE_DEPTH, seq(
        cond(biome_is(f"{NS}:sky_sea_reef"), block("minecraft:sand")),
        cond(nthr("minecraft:surface", -0.35, -0.05), block("minecraft:gravel")),
        cond(nthr("minecraft:surface", 0.45), block("minecraft:clay")),
        block("minecraft:sand"))),
    DEEPSLATE,
    block("minecraft:stone")))

def full(): return [-1.0, 1.0]
def params(**kw):
    p = {"temperature": full(), "humidity": full(), "continentalness": full(), "erosion": full(), "weirdness": full(), "depth": 0.0, "offset": 0.0}
    p.update(kw)
    return p

w(f'{NS}/dimension/sky_sea.json', {
    "type": f"{NS}:sky_sea",
    "generator": {
        "type": "minecraft:noise",
        "biome_source": {"type": "minecraft:multi_noise", "biomes": [
            {"biome": f"{NS}:sky_sea_islands", "parameters": params(depth=[0.5, 1.0])},
            {"biome": f"{NS}:sky_sea_ocean", "parameters": params(depth=[0.0, 0.5], temperature=[-1.0, 0.12])},
            {"biome": f"{NS}:sky_sea_reef", "parameters": params(depth=[0.0, 0.5], temperature=[0.12, 1.0])},
        ]},
        "settings": f"{NS}:sky_sea",
    }})

# ---------------------------------------------------------------- Stone Reach
amp = load(f'{V}/data/minecraft/worldgen/noise_settings/amplified.json')
amp.pop('debug_functions', None)
amp['material_rule'] = f'{NS}:stone_reach'
# No global sea: old ocean basins and rivers become dry gravel canyons. Aquifers still flood some caves.
amp['sea_level'] = -64
# Biome choice uses its own, shorter-wavelength noise so peaks/badlands alternate every few hundred blocks.
# Terrain still uses vanilla amplified functions (they reference minecraft:overworld/erosion directly).
w(f'{NS}/worldgen/noise/stone_reach/biome_erosion.json', {"base_amplitude": 1.0, "base_octave": -8, "octave_count": 2})
w(f'{NS}/worldgen/density_function/stone_reach/biome_erosion.json', cache(noise(f'{NS}:stone_reach/biome_erosion')))
amp['noise_router']['erosion'] = f'{NS}:stone_reach/biome_erosion' 
w(f'{NS}/worldgen/noise_settings/stone_reach.json', amp)

PEAK_SURFACE = None  # defined below
STONE_PEAKS, CANYONS, BADLANDS, CAVERNS = (f'{NS}:{b}' for b in ('stone_peaks', 'gravel_canyons', 'tuff_badlands', 'crystal_caverns'))
PEAK_SURFACE = seq(
    cond(nthr("minecraft:calcite", -0.0125, 0.0125), block("minecraft:calcite")),
    cond(nthr("minecraft:surface", -0.15, 0.15), block(f"{NS}:quartzite")),
    cond(nthr("minecraft:surface", 0.5), block("minecraft:andesite")),
    block("minecraft:stone"))
w(f'{NS}/worldgen/material_rule/stone_reach.json', seq(
    "minecraft:bedrock_floor",
    "minecraft:overworld/copper_ore_vein",
    "minecraft:overworld/iron_ore_vein",
    cond({"type": "minecraft:above_preliminary_surface"}, seq(
        # High ground looks like bare peaks whatever the biome: snow caps, stone, quartzite and calcite streaks.
        cond(biome_is(STONE_PEAKS, BADLANDS), cond({"type": "minecraft:y_above", "add_stone_depth": False, "anchor": {"absolute": 165}, "surface_depth_multiplier": 3}, seq(
            cond("minecraft:on_floor", cond({"type": "minecraft:y_above", "add_stone_depth": False, "anchor": {"absolute": 215}, "surface_depth_multiplier": 2},
                                            block("minecraft:snow_block"))),
            cond(SURFACE_DEPTH, PEAK_SURFACE)))),
        cond(biome_is(STONE_PEAKS), cond(SURFACE_DEPTH, PEAK_SURFACE)),
        cond(biome_is(CANYONS), cond(SURFACE_DEPTH, seq(
            cond(nthr("minecraft:gravel", -0.2, 0.2), block("minecraft:tuff")),
            block("minecraft:gravel")))),
        cond(biome_is(BADLANDS), cond({"type": "minecraft:stone_depth", "add_surface_depth": True, "offset": 0, "secondary_depth_range": 6, "surface_type": "floor"}, seq(
            cond(nthr("minecraft:surface", -1.0e9, -0.35), block("minecraft:calcite")),
            cond(nthr("minecraft:surface", 0.35), block("minecraft:andesite")),
            cond(nthr("minecraft:surface_secondary", 0.2), block("minecraft:polished_tuff")),
            block("minecraft:tuff")))))),
    cond(biome_is(CAVERNS), cond(SURFACE_DEPTH, cond(nthr("minecraft:surface", 0.3), block("minecraft:tuff")))),
    "minecraft:overworld/underground",
    block("minecraft:stone")))

entries = []
# Surface biomes (depth 0). Canyons: dry former oceans plus valleys where weirdness is near 0.
for wr in ([-1.0, -0.05], [0.05, 1.0]):
    entries += [
        {"biome": STONE_PEAKS, "parameters": params(continentalness=[-0.11, 1.0], erosion=[-1.0, 0.0], weirdness=wr)},
        {"biome": BADLANDS, "parameters": params(continentalness=[-0.11, 1.0], erosion=[0.0, 1.0], weirdness=wr)},
    ]
entries += [
    {"biome": CANYONS, "parameters": params(continentalness=[-1.2, -0.11])},
    {"biome": CANYONS, "parameters": params(continentalness=[-0.11, 1.0], weirdness=[-0.05, 0.05])},
    # Underground: everything deep enough below the surface.
    {"biome": CAVERNS, "parameters": params(depth=[0.5, 2.0])},
]
w(f'{NS}/dimension/stone_reach.json', {
    "type": f"{NS}:stone_reach",
    "generator": {"type": "minecraft:noise", "biome_source": {"type": "minecraft:multi_noise", "biomes": entries}, "settings": f"{NS}:stone_reach"}})

# ---------------------------------------------------------------- features
def placed(feature, *placement): return {"feature": feature, "placement": list(placement)}
def count(n): return {"type": "minecraft:count", "count": n}
IN_SQUARE = {"type": "minecraft:in_square"}
BIOME = {"type": "minecraft:biome"}
def hrange(kind, lo, hi, **extra):
    h = {"type": f"minecraft:{kind}", "min_inclusive": lo, "max_inclusive": hi}; h.update(extra)
    return {"type": "minecraft:height_range", "height": h}
def ab(y): return {"absolute": y}

# Waterfalls: water springs inside island sides. Springs need 4 solid neighbours + 1 open side.
w(f'{NS}/worldgen/feature/island_spring.json', {
    "type": "minecraft:spring_feature",
    "state": {"id": "minecraft:water", "properties": {"level": "8", "source": "true"}},
    "valid_blocks": [f"{NS}:island_stone", "minecraft:dirt", "minecraft:grass_block"]})
# Springs a few blocks under the island surface; only those at an island edge (one open side) succeed and spill over.
w(f'{NS}/worldgen/placed_feature/island_spring.json', placed(f"{NS}:island_spring", count(20), IN_SQUARE,
    {"type": "minecraft:heightmap", "heightmap": "WORLD_SURFACE_WG"},
    {"type": "minecraft:offset", "x": 0, "y": {"type": "minecraft:uniform", "min_inclusive": -5, "max_inclusive": -1}, "z": 0},
    BIOME))
# Drips: springs in the underside of islands, found by scanning up from below; water pours straight down into the sea.
w(f'{NS}/worldgen/feature/island_drip.json', {
    "type": "minecraft:spring_feature",
    "state": {"id": "minecraft:water", "properties": {"level": "8", "source": "true"}},
    "requires_block_below": False, "rock_count": 4, "hole_count": 1,
    "valid_blocks": [f"{NS}:island_stone", "minecraft:dirt", "minecraft:grass_block"]})
w(f'{NS}/worldgen/placed_feature/island_drip.json', placed(f"{NS}:island_drip", count(4), IN_SQUARE,
    hrange("uniform", ab(90), ab(200)),
    {"type": "minecraft:environment_scan", "direction_of_search": "up", "max_steps": 32,
     "target_condition": {"type": "minecraft:solid"}, "allowed_search_condition": {"type": "minecraft:matching_blocks", "blocks": "minecraft:air"}},
    BIOME))

w(f'{NS}/worldgen/feature/ore_sea_glass.json', {
    "type": "minecraft:ore", "discard_chance_on_air_exposure": 0.0, "size": 5,
    "targets": [{"state": {"id": f"{NS}:sea_glass"}, "target": {"predicate_type": "minecraft:block_match", "block": "minecraft:sand"}}]})
w(f'{NS}/worldgen/placed_feature/ore_sea_glass.json', placed(f"{NS}:ore_sea_glass", count(10), IN_SQUARE, hrange("uniform", ab(-10), ab(62)), BIOME))

w(f'{NS}/worldgen/feature/ore_cave_crystal.json', {
    "type": "minecraft:ore", "discard_chance_on_air_exposure": 0.0, "size": 10,
    "targets": [
        {"state": {"id": f"{NS}:cave_crystal"}, "target": {"predicate_type": "minecraft:tag_match", "tag": "minecraft:base_stone_overworld"}}]})
w(f'{NS}/worldgen/placed_feature/ore_cave_crystal.json', placed(f"{NS}:ore_cave_crystal", count(12), IN_SQUARE, hrange("uniform", ab(-60), ab(80)), BIOME))

w(f'{NS}/worldgen/feature/ore_quartzite.json', {
    "type": "minecraft:ore", "discard_chance_on_air_exposure": 0.0, "size": 48,
    "targets": [{"state": {"id": f"{NS}:quartzite"}, "target": {"predicate_type": "minecraft:tag_match", "tag": "minecraft:base_stone_overworld"}}]})
w(f'{NS}/worldgen/placed_feature/ore_quartzite.json', placed(f"{NS}:ore_quartzite", count(4), IN_SQUARE, hrange("uniform", ab(0), ab(320)), BIOME))

# Richer ores than the Overworld (reuse vanilla configured ore features with higher counts).
rich = {
    "ore_coal_rich": ("minecraft:ore_coal", 30, hrange("uniform", ab(0), {"below_top": 0})),
    "ore_iron_rich": ("minecraft:ore_iron", 20, hrange("trapezoid", ab(-24), ab(120))),
    "ore_copper_rich": ("minecraft:ore_copper_large", 16, hrange("trapezoid", ab(-16), ab(112))),
    "ore_gold_rich": ("minecraft:ore_gold", 8, hrange("trapezoid", ab(-64), ab(48))),
    "ore_diamond_rich": ("minecraft:ore_diamond_medium", 3, hrange("trapezoid", ab(-144), ab(16))),
}
for name, (feat, n, h) in rich.items():
    w(f'{NS}/worldgen/placed_feature/{name}.json', placed(feat, count(n), IN_SQUARE, h, BIOME))

# ---------------------------------------------------------------- biomes
def spawns(**cats):
    return {"modifier": "overlay", "argument": {"spawn_costs": {}, "spawns_by_category": cats}}
def sp(t, w_, lo, hi=None):
    c = lo if hi is None else {"type": "minecraft:uniform", "min_inclusive": lo, "max_inclusive": hi}
    return {"type": f"minecraft:{t}", "count": c, "weight": w_}
MONSTERS = [sp('spider', 100, 4), sp('zombie', 95, 4), sp('skeleton', 100, 4), sp('creeper', 100, 4), sp('enderman', 10, 1, 4), sp('witch', 5, 1)]
BAT = [sp('bat', 10, 8)]
GLOW = [sp('glow_squid', 10, 4, 6)]
VANILLA_ORES = ["minecraft:ore_dirt", "minecraft:ore_gravel", "minecraft:ore_granite_upper", "minecraft:ore_granite_lower", "minecraft:ore_diorite_upper",
                "minecraft:ore_diorite_lower", "minecraft:ore_andesite_upper", "minecraft:ore_andesite_lower", "minecraft:ore_tuff", "minecraft:ore_coal_upper",
                "minecraft:ore_coal_lower", "minecraft:ore_iron_upper", "minecraft:ore_iron_middle", "minecraft:ore_iron_small", "minecraft:ore_gold",
                "minecraft:ore_gold_lower", "minecraft:ore_redstone", "minecraft:ore_redstone_lower", "minecraft:ore_diamond", "minecraft:ore_diamond_medium",
                "minecraft:ore_diamond_large", "minecraft:ore_diamond_buried", "minecraft:ore_lapis", "minecraft:ore_lapis_buried", "minecraft:ore_copper"]
MUSIC = lambda s: {"default": {"max_delay": 24000, "min_delay": 12000, "sound": s}}
UNDERWATER_MUSIC = {"creative": {"max_delay": 24000, "min_delay": 12000, "sound": "minecraft:music.creative"},
                    "default": {"max_delay": 24000, "min_delay": 12000, "sound": "minecraft:music.game"},
                    "underwater": {"max_delay": 24000, "min_delay": 12000, "sound": "minecraft:music.under_water"}}

def biome(name, temperature, downfall, attrs, features, water_color="#3f76e4", precipitation=True, carvers=None):
    assert len(features) == 11, name
    w(f'{NS}/worldgen/biome/{name}.json', {
        "attributes": attrs,
        "carvers": carvers if carvers is not None else [],
        "downfall": downfall,
        "effects": {"water_color": water_color},
        "features": features,
        "has_precipitation": precipitation,
        "temperature": temperature})

SKY = "#7fd8ff"
biome("sky_sea_islands", 0.7, 0.6, {
    "minecraft:audio/background_music": MUSIC("minecraft:music.overworld.meadow"),
    "minecraft:gameplay/natural_mob_spawns": spawns(
        ambient=BAT,
        creature=[sp('sheep', 12, 4), sp('pig', 10, 4), sp('chicken', 10, 4), sp('cow', 8, 4), sp('rabbit', 4, 2, 3)],
        monster=MONSTERS),
    "minecraft:visual/sky_color": SKY}, [
    [], [], [], [], [], [],
    ["minecraft:ore_coal_upper", "minecraft:ore_iron_upper", "minecraft:ore_copper", "minecraft:ore_emerald"],
    [],
    [f"{NS}:island_spring", f"{NS}:island_drip"],
    ["minecraft:trees_meadow", "minecraft:trees_birch_and_oak_leaf_litter", "minecraft:flower_meadow", "minecraft:patch_grass_meadow",
     "minecraft:patch_tall_grass_2", "minecraft:patch_pumpkin", "minecraft:wildflowers_meadow"],
    ["minecraft:freeze_top_layer"]], water_color="#43d5ee")

biome("sky_sea_ocean", 0.5, 0.5, {
    "minecraft:audio/background_music": UNDERWATER_MUSIC,
    "minecraft:gameplay/natural_mob_spawns": spawns(
        ambient=BAT, monster=[sp('drowned', 5, 1)] + MONSTERS, underground_water_creature=GLOW,
        water_ambient=[sp('cod', 10, 3, 6), sp('salmon', 5, 1, 5)],
        water_creature=[sp('squid', 3, 1, 4), sp('dolphin', 2, 1, 2)]),
    "minecraft:visual/sky_color": SKY,
    "minecraft:visual/water_fog_color": "#06304f"}, [
    [], [], [], [], [], [],
    VANILLA_ORES + ["minecraft:underwater_magma", "minecraft:disk_sand", "minecraft:disk_clay", "minecraft:disk_gravel", f"{NS}:ore_sea_glass"],
    [], [],
    ["minecraft:seagrass_deep", "minecraft:kelp_cold"],
    []], water_color="#3d8ee0", carvers=["minecraft:cave", "minecraft:canyon"])

biome("sky_sea_reef", 0.8, 0.5, {
    "minecraft:audio/background_music": UNDERWATER_MUSIC,
    "minecraft:gameplay/natural_mob_spawns": spawns(
        ambient=BAT, monster=[sp('drowned', 5, 1)] + MONSTERS, underground_water_creature=GLOW,
        water_ambient=[sp('tropical_fish', 25, 8, 8), sp('pufferfish', 15, 1, 3)],
        water_creature=[sp('squid', 1, 1, 2), sp('dolphin', 2, 1, 2)]),
    "minecraft:visual/sky_color": SKY,
    "minecraft:visual/water_fog_color": "#041f33"}, [
    [], [], [], [], [], [],
    VANILLA_ORES + ["minecraft:underwater_magma", "minecraft:disk_sand", f"{NS}:ore_sea_glass"],
    [], [],
    ["minecraft:warm_ocean_vegetation", "minecraft:seagrass_warm", "minecraft:sea_pickle", "minecraft:kelp_warm"],
    []], water_color="#43d5ee", carvers=["minecraft:cave", "minecraft:canyon"])

STONE_SKY = "#a7b1bf"
RICH = [f"{NS}:{n}" for n in rich]
CAVE_CARVERS = ["minecraft:cave", "minecraft:cave_extra_underground", "minecraft:canyon"]
STONE_ORES = VANILLA_ORES + RICH + [f"{NS}:ore_quartzite"]
biome("stone_peaks", 0.2, 0.3, {
    "minecraft:audio/background_music": MUSIC("minecraft:music.overworld.stony_peaks"),
    "minecraft:gameplay/natural_mob_spawns": spawns(ambient=BAT, creature=[sp('goat', 5, 1, 3)], monster=MONSTERS, underground_water_creature=GLOW),
    "minecraft:visual/sky_color": STONE_SKY}, [
    [], ["minecraft:lake_lava_underground", "minecraft:lake_lava_surface"], ["minecraft:amethyst_geode"], ["minecraft:monster_room", "minecraft:monster_room_deep"],
    [], [], STONE_ORES + ["minecraft:ore_emerald"], ["minecraft:ore_infested"], ["minecraft:spring_water", "minecraft:spring_lava"], ["minecraft:glow_lichen"],
    ["minecraft:freeze_top_layer"]], carvers=CAVE_CARVERS)

biome("gravel_canyons", 0.6, 0.1, {
    "minecraft:audio/background_music": MUSIC("minecraft:music.overworld.badlands"),
    "minecraft:gameplay/natural_mob_spawns": spawns(ambient=BAT, creature=[sp('rabbit', 4, 2, 3)], monster=MONSTERS + [sp('husk', 40, 4)], underground_water_creature=GLOW),
    "minecraft:visual/sky_color": STONE_SKY}, [
    [], ["minecraft:lake_lava_underground", "minecraft:lake_lava_surface"], ["minecraft:amethyst_geode"], ["minecraft:monster_room", "minecraft:monster_room_deep"],
    [], [], STONE_ORES, [], ["minecraft:spring_water", "minecraft:spring_lava"], ["minecraft:glow_lichen", "minecraft:patch_dry_grass_badlands"],
    ["minecraft:freeze_top_layer"]], precipitation=False, carvers=CAVE_CARVERS)

biome("tuff_badlands", 0.8, 0.0, {
    "minecraft:audio/background_music": MUSIC("minecraft:music.overworld.badlands"),
    "minecraft:gameplay/natural_mob_spawns": spawns(ambient=BAT, monster=MONSTERS, underground_water_creature=GLOW),
    "minecraft:visual/sky_color": STONE_SKY}, [
    [], ["minecraft:lake_lava_underground", "minecraft:lake_lava_surface"], ["minecraft:amethyst_geode"], ["minecraft:monster_room", "minecraft:monster_room_deep"],
    [], [], STONE_ORES, [], ["minecraft:spring_water", "minecraft:spring_lava"], ["minecraft:glow_lichen"], []], precipitation=False, carvers=CAVE_CARVERS)

biome("crystal_caverns", 0.8, 0.4, {
    "minecraft:audio/background_music": MUSIC("minecraft:music.overworld.dripstone_caves"),
    "minecraft:gameplay/natural_mob_spawns": spawns(ambient=BAT, monster=MONSTERS, underground_water_creature=GLOW),
    "minecraft:visual/sky_color": STONE_SKY}, [
    [], ["minecraft:lake_lava_underground"], ["minecraft:amethyst_geode", "minecraft:large_dripstone"], ["minecraft:monster_room", "minecraft:monster_room_deep"],
    [], [], STONE_ORES + [f"{NS}:ore_cave_crystal"], ["minecraft:dripstone_cluster", "minecraft:pointed_dripstone"],
    ["minecraft:spring_water", "minecraft:spring_lava"], ["minecraft:glow_lichen"], []], carvers=CAVE_CARVERS)

# ---------------------------------------------------------------- tags
def tag(rel, values): w(rel, {"replace": False, "values": values})
# Let vanilla ores generate inside island stone.
tag('minecraft/tags/block/stone_ore_replaceables.json', [f"{NS}:island_stone"])
tag('minecraft/tags/worldgen/biome/has_structure/shipwreck.json', [f"{NS}:sky_sea_ocean", f"{NS}:sky_sea_reef"])
tag('minecraft/tags/worldgen/biome/has_structure/ocean_ruin_cold.json', [f"{NS}:sky_sea_ocean"])
tag('minecraft/tags/worldgen/biome/has_structure/ocean_ruin_warm.json', [f"{NS}:sky_sea_reef"])
tag('minecraft/tags/worldgen/biome/has_structure/mineshaft.json', [STONE_PEAKS, BADLANDS, CANYONS, CAVERNS])
print('ok')
