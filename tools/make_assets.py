"""Recolor the auto-smelting upgrade outline and write the tier recipes."""
import json
import sys
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
if len(sys.argv) < 2:
    raise SystemExit("usage: python tools/make_assets.py path/to/auto_smelting_upgrade.png")
SRC_PNG = Path(sys.argv[1])
TEX_DIR = ROOT / "src/main/resources/assets/furnacebackpacks/textures/item"
MODEL_DIR = ROOT / "src/main/resources/assets/furnacebackpacks/models/item"
OVERRIDE = ROOT / "src/main/resources/assets/sophisticatedbackpacks/models/item/auto_smelting_upgrade.json"
RECIPE_DIR = ROOT / "src/main/resources/data/furnacebackpacks/recipe"

# bright, dark, rivet. These replace the gold frame only.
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

FRAME = {
    (255, 216, 62, 255): 0,
    (84, 39, 22, 255): 1,
    (193, 193, 193, 255): 2,
}

NAMES = {
    "copper": "Copper",
    "iron": "Iron",
    "silver": "Silver",
    "gold": "Gold",
    "diamond": "Diamond",
    "emerald": "Emerald",
    "crystal": "Crystal",
    "obsidian": "Obsidian",
    "netherite": "Netherite",
    "allthemodium": "Allthemodium",
    "vibranium": "Vibranium",
    "unobtainium": "Unobtainium",
}

# (result tier, previous tier or None for the plain auto-smelter, upgrade item, needs allthemodium)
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

BATCH = {"allthemodium", "vibranium", "unobtainium"}


def recolor():
    base = Image.open(SRC_PNG).convert("RGBA")
    TEX_DIR.mkdir(parents=True, exist_ok=True)
    MODEL_DIR.mkdir(parents=True, exist_ok=True)
    overrides = []
    for index, (tier, colors) in enumerate(COLORS.items(), start=21001):
        image = base.copy()
        pixels = image.load()
        for y in range(image.height):
            for x in range(image.width):
                slot = FRAME.get(pixels[x, y])
                if slot is not None:
                    red, green, blue = colors[slot]
                    pixels[x, y] = (red, green, blue, 255)
        image.save(TEX_DIR / f"auto_smelting_{tier}.png")
        model = {
            "parent": "minecraft:item/generated",
            "textures": {"layer0": f"furnacebackpacks:item/auto_smelting_{tier}"},
        }
        (MODEL_DIR / f"auto_smelting_{tier}.json").write_text(json.dumps(model, indent=2) + "\n", encoding="utf-8")
        overrides.append({"predicate": {"custom_model_data": index}, "model": f"furnacebackpacks:item/auto_smelting_{tier}"})
    parent = {
        "parent": "minecraft:item/generated",
        "textures": {"layer0": "sophisticatedbackpacks:item/auto_smelting_upgrade"},
        "overrides": overrides,
    }
    OVERRIDE.parent.mkdir(parents=True, exist_ok=True)
    OVERRIDE.write_text(json.dumps(parent, indent=2) + "\n", encoding="utf-8")


def component_text(text, color=None):
    payload = {"italic": False, "text": text}
    if color:
        payload["color"] = color
    return json.dumps(payload, separators=(",", ":"))


def previous_ingredient(previous):
    if previous is None:
        # 1.21.1 rejects a "!" component key, so exclude every tier instead.
        children = [
            {
                "type": "neoforge:components",
                "items": "sophisticatedbackpacks:auto_smelting_upgrade",
                "strict": False,
                "components": {"minecraft:custom_data": {"sif_tier": tier}},
            }
            for tier in COLORS
        ]
        return {
            "type": "neoforge:difference",
            "base": {"item": "sophisticatedbackpacks:auto_smelting_upgrade"},
            "subtracted": {"type": "neoforge:compound", "children": children},
        }
    return {
        "type": "neoforge:components",
        "items": "sophisticatedbackpacks:auto_smelting_upgrade",
        "strict": False,
        "components": {"minecraft:custom_data": {"sif_tier": previous}},
    }


def write_recipes():
    RECIPE_DIR.mkdir(parents=True, exist_ok=True)
    for old in RECIPE_DIR.glob("*.json"):
        old.unlink()
    for result, previous, upgrade, needs_atm in RECIPES:
        model = 21001 + list(COLORS).index(result)
        if result in BATCH:
            lore = f"Matches the {NAMES[result]} furnace, including how many items it smelts at once."
        else:
            lore = f"Matches the {NAMES[result]} furnace. One item per cook."
        recipe = {
            "type": "minecraft:crafting_shapeless",
            "category": "misc",
            "ingredients": [
                previous_ingredient(previous),
                {"item": upgrade},
            ],
            "result": {
                "id": "sophisticatedbackpacks:auto_smelting_upgrade",
                "count": 1,
                "components": {
                    "minecraft:custom_name": component_text(f"{NAMES[result]} Auto-Smelting Upgrade"),
                    "minecraft:lore": [component_text(lore, "gray")],
                    "minecraft:custom_model_data": model,
                    "minecraft:custom_data": {"sif_tier": result},
                },
            },
        }
        if needs_atm:
            recipe["neoforge:conditions"] = [{"type": "neoforge:mod_loaded", "modid": "allthemodium"}]
        source = "auto" if previous is None else previous
        name = f"{result}_from_{source}.json"
        if (RECIPE_DIR / name).exists():
            name = f"{result}_from_{source}_{upgrade.split(':')[1]}.json"
        (RECIPE_DIR / name).write_text(json.dumps(recipe, indent=2) + "\n", encoding="utf-8")


if __name__ == "__main__":
    recolor()
    write_recipes()
    print("assets written")
