"""Paint the Manual Packager tape roll and the upright stock-terminal tablet."""
import json
import math
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parents[1]
TEX = ROOT / "src/main/resources/assets/stockterminal/textures/item"
MODEL = ROOT / "src/main/resources/assets/stockterminal/models/item"


def paint_tablet():
    image = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    pixels = image.load()
    for y in range(24):
        for x in range(24):
            pixels[x, y] = (188, 194, 202, 255)
    for y in range(2, 22):
        for x in range(2, 22):
            pixels[x, y] = (46, 52, 68, 255)
    for y in range(4, 20):
        for x in range(4, 20):
            pixels[x, y] = (78, 132, 228, 255)
    for x in range(5, 19):
        pixels[x, 6] = (96, 224, 236, 255)
    for row, width in ((8, 12), (10, 13), (12, 11), (14, 13), (16, 9)):
        for x in range(5, 5 + width):
            pixels[x, row] = (214, 222, 232, 255)
    pixels[16, 8] = (214, 64, 78, 255)
    for y in range(24, 32):
        for x in range(24):
            pixels[x, y] = (58, 62, 72, 255)
    for y in range(12):
        for x in range(24, 32):
            pixels[x, y] = (196, 154, 72, 255) if (x + y) % 5 else (214, 176, 92, 255)
    for y in range(16, 24):
        for x in range(24, 32):
            pixels[x, y] = (186, 48, 78, 255)
    for y in range(18, 22):
        for x in range(26, 30):
            pixels[x, y] = (255, 92, 128, 255)
    image.save(TEX / "stock_terminal.png")


def paint_tape():
    image = Image.new("RGBA", (32, 32), (0, 0, 0, 0))
    pixels = image.load()
    center = 9.5
    for y in range(20):
        for x in range(20):
            distance = math.hypot(x - center, y - center)
            if distance > 9.4:
                color = (0, 0, 0, 0)
            elif distance > 8.3:
                color = (62, 74, 92, 255)
            elif distance > 6.7:
                color = (138, 154, 176, 255)
            elif distance > 5.3:
                color = (86, 100, 120, 255)
            elif distance > 3.9:
                color = (158, 174, 194, 255)
            elif distance > 2.7:
                color = (112, 128, 150, 255)
            elif distance > 1.7:
                color = (92, 60, 36, 255)
            else:
                color = (128, 84, 48, 255)
            pixels[x, y] = color
    for y in range(16):
        for x in range(20, 32):
            shade = 168 + (x + y) % 3 * 10
            pixels[x, y] = (shade, shade + 8, shade + 16, 255)
    for y in range(20, 32):
        for x in range(16):
            pixels[x, y] = (36, 38, 44, 255)
    for y in range(16, 32):
        for x in range(16, 32):
            stripe = 96 if (y // 2) % 2 == 0 else 118
            pixels[x, y] = (stripe + 16, stripe - 18, 36, 255)
    image.save(TEX / "parcel_press.png")


def face(uv):
    return {"uv": uv, "texture": "#0"}


def element(start, end, uv, rotation=None):
    entry = {
        "from": [round(value, 2) for value in start],
        "to": [round(value, 2) for value in end],
        "faces": {side: face(uv) for side in ("north", "south", "east", "west", "up", "down")},
    }
    if rotation is not None:
        entry["rotation"] = rotation
    return entry


def write_tape_model():
    cx, cy, cz = 11.0, 10.4, 8.0
    wide, short, depth = 4.7, 3.35, 1.7
    tape = [0, 0, 10, 10]
    edge = [0, 0, 10, 2]
    metal = [10, 0, 16, 6]
    body = [0, 10, 8, 16]
    grip = [8, 8, 16, 16]
    origin = [cx, cy, cz]
    roll = [
        element((cx - wide, cy - short, cz - depth), (cx + wide, cy + short, cz + depth), edge),
        element((cx - short, cy - wide, cz - depth), (cx + short, cy + wide, cz + depth), edge),
        element((cx - wide, cy - short, cz - depth), (cx + wide, cy + short, cz + depth), edge,
                {"angle": 45, "axis": "z", "origin": origin}),
        element((cx - wide, cy - short, cz - depth), (cx + wide, cy + short, cz + depth), edge,
                {"angle": -45, "axis": "z", "origin": origin}),
    ]
    for entry in roll:
        entry["faces"]["south"] = face(tape)
    inner = 0.72
    face_z = cz + depth - 0.15
    roll += [
        element((cx - wide * inner, cy - short * inner, face_z), (cx + wide * inner, cy + short * inner, face_z + 0.45), tape),
        element((cx - short * inner, cy - wide * inner, face_z), (cx + short * inner, cy + wide * inner, face_z + 0.45), tape),
        element((cx - 1.35, cy - 1.35, face_z + 0.35), (cx + 1.35, cy + 1.35, face_z + 0.85), [4, 4, 6, 6]),
    ]
    parts = roll + [
        element((3.2, 5.5, 6.7), (7.6, 9.0, 9.3), body),
        element((1.8, 8.15, 6.9), (6.6, 9.55, 9.15), metal),
        element((4.4, 7.35, 7.15), (9.2, 8.35, 8.85), metal),
        element((5.15, 0.35, 7.05), (7.35, 5.7, 8.85), grip),
    ]
    # South faces of the roll show the painted disc. The overlapping bars use the ring edge
    # so the thickness reads as tape, and the front plate uses the full disc.
    model = {
        "gui_light": "front",
        "textures": {"0": "stockterminal:item/parcel_press", "particle": "stockterminal:item/parcel_press"},
        "elements": parts,
        "display": {
            "gui": {"rotation": [30, 225, 0], "translation": [0, 0, 0], "scale": [0.68, 0.68, 0.68]},
            "ground": {"translation": [0, 2, 0], "scale": [0.35, 0.35, 0.35]},
            "fixed": {"rotation": [0, 180, 0], "scale": [0.6, 0.6, 0.6]},
            "thirdperson_righthand": {"rotation": [0, -67.5, 0], "translation": [0, 3.0, 0.5], "scale": [0.48, 0.48, 0.48]},
            "thirdperson_lefthand": {"rotation": [0, 67.5, 0], "translation": [0, 3.0, 0.5], "scale": [0.48, 0.48, 0.48]},
            "firstperson_righthand": {"rotation": [0, -67.5, 0], "translation": [1.6, 2.2, 0.4], "scale": [0.8, 0.8, 0.8]},
            "firstperson_lefthand": {"rotation": [0, 67.5, 0], "translation": [1.6, 2.2, 0.4], "scale": [0.8, 0.8, 0.8]},
        },
    }
    (MODEL / "parcel_press.json").write_text(json.dumps(model, indent=2) + "\n", encoding="utf-8")


def write_tablet_model():
    screen = [0, 0, 12, 12]
    body = [0, 12, 12, 16]
    brass = [12, 0, 16, 6]
    bulb = [12, 8, 16, 12]
    elements = [
        {
            "from": [1.2, 1.0, 7.35],
            "to": [14.8, 12.2, 8.65],
            "faces": {
                "north": {"uv": body, "texture": "#0"},
                "south": {"uv": body, "texture": "#0"},
                "east": {"uv": brass, "texture": "#0"},
                "west": {"uv": brass, "texture": "#0"},
                "up": {"uv": brass, "texture": "#0"},
                "down": {"uv": body, "texture": "#0"},
            },
        },
        {
            "from": [2.0, 1.8, 7.2],
            "to": [14.0, 11.2, 7.4],
            "faces": {
                "north": {"uv": screen, "texture": "#0"},
                "south": {"uv": body, "texture": "#0"},
                "east": {"uv": brass, "texture": "#0"},
                "west": {"uv": brass, "texture": "#0"},
                "up": {"uv": brass, "texture": "#0"},
                "down": {"uv": brass, "texture": "#0"},
            },
        },
        {
            "from": [2.0, 1.8, 8.6],
            "to": [14.0, 11.2, 8.8],
            "faces": {
                "north": {"uv": body, "texture": "#0"},
                "south": {"uv": screen, "texture": "#0"},
                "east": {"uv": brass, "texture": "#0"},
                "west": {"uv": brass, "texture": "#0"},
                "up": {"uv": brass, "texture": "#0"},
                "down": {"uv": brass, "texture": "#0"},
            },
        },
        {
            "from": [7.35, 12.15, 7.55],
            "to": [8.65, 13.45, 8.45],
            "faces": {side: {"uv": brass, "texture": "#0"} for side in ("north", "south", "east", "west", "up", "down")},
        },
        {
            "from": [7.05, 13.4, 7.3],
            "to": [8.95, 14.85, 8.7],
            "faces": {side: {"uv": bulb, "texture": "#0"} for side in ("north", "south", "east", "west", "up", "down")},
        },
    ]
    model = {
        "gui_light": "front",
        "textures": {"0": "stockterminal:item/stock_terminal", "particle": "stockterminal:item/stock_terminal"},
        "elements": elements,
        "display": {
            "gui": {"rotation": [30, 225, 0], "translation": [0, 0, 0], "scale": [0.75, 0.75, 0.75]},
            "ground": {"translation": [0, 2, 0], "scale": [0.35, 0.35, 0.35]},
            "fixed": {"rotation": [0, 180, 0], "scale": [0.7, 0.7, 0.7]},
            "thirdperson_righthand": {"rotation": [22.5, -67.5, 0], "translation": [0, 3.2, 0.4], "scale": [0.55, 0.55, 0.55]},
            "thirdperson_lefthand": {"rotation": [22.5, 67.5, 0], "translation": [0, 3.2, 0.4], "scale": [0.55, 0.55, 0.55]},
            "firstperson_righthand": {"rotation": [22.5, -67.5, 0], "translation": [0.8, 2.4, 0.5], "scale": [0.92, 0.92, 0.92]},
            "firstperson_lefthand": {"rotation": [22.5, 67.5, 0], "translation": [0.8, 2.4, 0.5], "scale": [0.92, 0.92, 0.92]},
        },
    }
    (MODEL / "stock_terminal.json").write_text(json.dumps(model, indent=2) + "\n", encoding="utf-8")


if __name__ == "__main__":
    paint_tablet()
    paint_tape()
    write_tape_model()
    write_tablet_model()
    print("painted")
