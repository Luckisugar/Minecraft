"""Recolor the plain smelting upgrade and write its tier recipes. Does not touch auto assets."""
import json
import math
import struct
import zipfile
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
PACK = Path(r"C:\Users\Luckysugar\curseforge\minecraft\Instances\Infinity Legacy II\mods")
TEX_DIR = ROOT / "src/main/resources/assets/furnacebackpacks/textures/item"
MODEL_DIR = ROOT / "src/main/resources/assets/furnacebackpacks/models/item"
RECIPE_DIR = ROOT / "src/main/resources/data/furnacebackpacks/recipe"
STRUCTURE = ROOT / "src/main/resources/data/furnacebackpacks/structure/empty.nbt"

COLORS = {
    "copper": ((224, 122, 80), (122, 58, 32), (245, 190, 160)),
    "iron": ((216, 216, 216), (78, 78, 78), (255, 255, 255)),
    "silver": ((214, 226, 232), (110, 132, 146), (255, 255, 255)),
    "gold": ((255, 216, 62), (84, 39, 22), (193, 193, 193)),
    "diamond": ((72, 224, 214), (18, 96, 112), (186, 255, 248)),
    "emerald": ((48, 206, 88), (12, 96, 40), (168, 255, 190)),
    "crystal": ((206, 156, 255), (96, 48, 156), (244, 228, 255)),
    "obsidian": ((132, 92, 176), (48, 24, 72), (196, 170, 230)),
    "netherite": ((156, 116, 108), (62, 46, 44), (198, 176, 168)),
    "allthemodium": ((244, 196, 52), (132, 96, 16), (255, 228, 140)),
    "vibranium": ((46, 224, 156), (10, 104, 68), (176, 255, 220)),
    "unobtainium": ((226, 76, 255), (114, 18, 136), (255, 188, 255)),
}
FRAME = [
    (255, 216, 62),
    (84, 39, 22),
    (193, 193, 193),
]
RECIPES = [
    ("copper", None, "ironfurnaces:upgrade_copper", False),
    ("iron", None, "ironfurnaces:upgrade_iron", False),
    ("iron", "copper", "ironfurnaces:upgrade_iron2", False),
    ("silver", "copper", "ironfurnaces:upgrade_silver", False),
    ("silver", "iron", "ironfurnaces:upgrade_silver2", False),
    ("gold", "iron", "ironfurnaces:upgrade_gold", False),
    ("gold", "silver", "ironfurnaces:upgrade_gold2", False),
    ("diamond", "gold", "ironfurnaces:upgrade_diamond", False),
    ("emerald", "diamond", "ironfurnaces:upgrade_emerald", False),
    ("crystal", "diamond", "ironfurnaces:upgrade_crystal", False),
    ("obsidian", "emerald", "ironfurnaces:upgrade_obsidian", False),
    ("obsidian", "crystal", "ironfurnaces:upgrade_obsidian2", False),
    ("netherite", "obsidian", "ironfurnaces:upgrade_netherite", False),
    ("allthemodium", "netherite", "ironfurnaces:upgrade_allthemodium", True),
    ("vibranium", "allthemodium", "ironfurnaces:upgrade_vibranium", True),
    ("unobtainium", "vibranium", "ironfurnaces:upgrade_unobtainium", True),
]


def nearest_frame(pixel):
    red, green, blue, alpha = pixel
    if alpha < 200:
        return None
    best = None
    best_distance = 46 * 46
    for index, (frame_red, frame_green, frame_blue) in enumerate(FRAME):
        distance = (red - frame_red) ** 2 + (green - frame_green) ** 2 + (blue - frame_blue) ** 2
        if distance < best_distance:
            best = index
            best_distance = distance
    return best


def load_smelting_png():
    jar = next(PACK.glob("sophisticatedbackpacks-*.jar"))
    with zipfile.ZipFile(jar) as archive:
        with archive.open("assets/sophisticatedbackpacks/textures/item/smelting_upgrade.png") as handle:
            return Image.open(handle).convert("RGBA")


def recolor():
    base = load_smelting_png()
    TEX_DIR.mkdir(parents=True, exist_ok=True)
    MODEL_DIR.mkdir(parents=True, exist_ok=True)
    painted = 0
    for tier, colors in COLORS.items():
        image = base.copy()
        pixels = image.load()
        for y in range(image.height):
            for x in range(image.width):
                slot = nearest_frame(pixels[x, y])
                if slot is None:
                    continue
                red, green, blue = colors[slot]
                pixels[x, y] = (red, green, blue, 255)
                painted += 1
        image.save(TEX_DIR / f"smelting_{tier}.png")
        model = {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": f"furnacebackpacks:item/smelting_{tier}"},
        }
        (MODEL_DIR / f"smelting_{tier}.json").write_text(json.dumps(model, indent=2) + "\n", encoding="utf-8")
    print(f"recolored {painted} frame pixels across {len(COLORS)} smelting textures")


def write_recipes():
    RECIPE_DIR.mkdir(parents=True, exist_ok=True)
    for result, previous, upgrade, needs_mod in RECIPES:
        if previous is None:
            ingredient = {"item": "sophisticatedbackpacks:smelting_upgrade"}
            name = f"smelting_{result}_from_base"
        else:
            ingredient = {"item": f"furnacebackpacks:smelting_{previous}"}
            name = f"smelting_{result}_from_{previous}"
        recipe = {
            "type": "minecraft:crafting_shapeless",
            "category": "misc",
            "ingredients": [ingredient, {"item": upgrade}],
            "result": {"id": f"furnacebackpacks:smelting_{result}", "count": 1},
        }
        if needs_mod:
            recipe["neoforge:conditions"] = [{"type": "neoforge:mod_loaded", "modid": "allthemodium"}]
        path = RECIPE_DIR / f"{name}.json"
        if path.exists():
            path = RECIPE_DIR / f"{name}_{upgrade.split(':')[1]}.json"
        path.write_text(json.dumps(recipe, indent=2) + "\n", encoding="utf-8")
        print("recipe", path.name)


def nbt_string(text):
    raw = text.encode("utf-8")
    return struct.pack(">H", len(raw)) + raw


def named(tag_type, name, payload):
    return bytes([tag_type]) + nbt_string(name) + payload


def compound(pairs):
    body = b"".join(named(tag_type, name, payload) for tag_type, name, payload in pairs)
    return body + b"\x00"


def tag_list(element_type, payloads):
    return bytes([element_type]) + struct.pack(">i", len(payloads)) + b"".join(payloads)


def tag_int(value):
    return struct.pack(">i", value)


def write_empty_structure():
    block = compound([
        (9, "pos", tag_list(3, [tag_int(0), tag_int(0), tag_int(0)])),
        (3, "state", tag_int(0)),
    ])
    palette = compound([(8, "Name", nbt_string("minecraft:air"))])
    root = compound([
        (9, "size", tag_list(3, [tag_int(1), tag_int(1), tag_int(1)])),
        (9, "entities", tag_list(10, [])),
        (9, "blocks", tag_list(10, [block])),
        (9, "palette", tag_list(10, [palette])),
        (3, "DataVersion", tag_int(3955)),
    ])
    import gzip
    STRUCTURE.parent.mkdir(parents=True, exist_ok=True)
    STRUCTURE.write_bytes(gzip.compress(named(10, "", root)))
    print("structure", STRUCTURE)


if __name__ == "__main__":
    recolor()
    write_recipes()
    write_empty_structure()
