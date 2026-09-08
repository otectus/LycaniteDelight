#!/usr/bin/env python3
"""Render a nearest-neighbor contact sheet of the actual shipped sprites (requires Pillow)."""
from pathlib import Path
from PIL import Image, ImageDraw, ImageFont
import textwrap

ROOT = Path(__file__).resolve().parents[1]
TEXTURES = ROOT / "src/main/resources/assets/lycanitesdelight/textures/item"
CUTS = ["arisaur_steak", "aspid_cutlet", "bobeko_chop", "concapede_segment", "ika_tentacle",
        "jouste_haunch", "krake_steak", "maka_ribs", "silex_fillet", "yale_shank"]
GROUPS = [
    ("RAW CUTS  /  supplied artwork", CUTS),
    ("COOKED CUTS  /  supplied artwork", ["cooked_" + name for name in CUTS]),
    ("INGREDIENTS & MARINADES  /  new artwork", ["monster_stock", "venom_reduction", "veshoney_glaze",
        "elemental_spice", "fire_marinated_cut", "frost_marinated_cut", "water_marinated_cut",
        "shadow_marinated_cut", "venom_cured_cut"]),
    ("EVENT DISHES  /  new artwork", ["emberguard_roast", "stormwatch_chowder", "nightwatch_custard", "plague_doctor_broth"]),
]


def render():
    canvas = Image.new("RGB", (1080, 730), "#272223")
    draw = ImageDraw.Draw(canvas)
    font = ImageFont.load_default()
    draw.text((24, 19), "LYCANITE DELIGHT  /  FOOD TEXTURES", fill="#efdfbd", font=font)
    draw.text((24, 38), "Actual 16 x 16 assets, enlarged 5x without smoothing", fill="#bda98b", font=font)
    for row, (heading, names) in enumerate(GROUPS):
        top = 74 + row * 160
        draw.line((24, top, 1056, top), fill="#4a3931")
        draw.text((24, top + 10), heading, fill="#d6ad77", font=font)
        for col, name in enumerate(names):
            x = 24 + col * 104
            sprite = Image.open(TEXTURES / (name + ".png")).convert("RGBA")
            sprite = sprite.resize((80, 80), Image.Resampling.NEAREST)
            canvas.paste(sprite, (x + 8, top + 30), sprite)
            label = name.removeprefix("cooked_").replace("_", " ")
            if row == 2:
                label = label.replace("marinated", "marinade")
            draw.multiline_text((x, top + 116), "\n".join(textwrap.wrap(label, width=15)),
                                fill="#dfd4bc", font=font, spacing=3)
    destination = ROOT / "docs/art/food-textures.png"
    destination.parent.mkdir(parents=True, exist_ok=True)
    canvas.save(destination)
    print(destination)


if __name__ == "__main__":
    render()
