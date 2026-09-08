#!/usr/bin/env python3
"""Render the shipped cuboid models with their actual PNG atlases for visual review.

Uses an orthographic CPU depth buffer and nearest-neighbor texture sampling. This is an
asset preview, not an in-game screenshot. Requires Pillow and NumPy; run from any folder.
"""
from pathlib import Path
import json
import math

import numpy as np
from PIL import Image, ImageDraw, ImageFont

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "src/generated/resources/assets/lycanitesdelight"
TEXTURES = ROOT / "src/main/resources/assets/lycanitesdelight/textures/block"
OUT = ROOT / "docs/art/feast-preview.png"
FEASTS = [
    ("dragonfire_banquet", "Dragonfire banquet", "Glazed roasts · bone handles"),
    ("abyssal_seafood_platter", "Abyssal seafood platter", "Fish fillets · curled prawns"),
    ("shadow_supper", "Shadow supper", "Roasted mushrooms · dark grains"),
    ("lushstone_garden_pie", "Lushstone garden pie", "Garden filling · golden lattice"),
]


def font(size, bold=False):
    filename = "segoeuib.ttf" if bold else "segoeui.ttf"
    for path in [Path("C:/Windows/Fonts") / filename,
                 Path("/usr/share/fonts/truetype/dejavu/DejaVuSans.ttf")]:
        if path.exists():
            return ImageFont.truetype(str(path), size)
    return ImageFont.load_default(size=size)


def project(vertices, size, scale):
    xyz = np.asarray(vertices, dtype=float)
    x, y, z = xyz.T
    return np.stack(((x - z) / math.sqrt(2) * scale + size[0] / 2,
                     ((x + z - 16) / (2 * math.sqrt(2)) - y * math.sqrt(3) / 2)
                     * scale + size[1] * 0.60,
                     (x + z) * math.sqrt(3 / 8) + y * 0.5), axis=1)


def triangle(buffer, depth_buffer, projected, uvs, atlas, shade):
    a, b, c = projected
    min_x = max(0, math.floor(min(a[0], b[0], c[0])))
    max_x = min(buffer.shape[1] - 1, math.ceil(max(a[0], b[0], c[0])))
    min_y = max(0, math.floor(min(a[1], b[1], c[1])))
    max_y = min(buffer.shape[0] - 1, math.ceil(max(a[1], b[1], c[1])))
    if min_x > max_x or min_y > max_y:
        return
    yy, xx = np.mgrid[min_y:max_y + 1, min_x:max_x + 1].astype(float)
    xx += 0.5
    yy += 0.5
    den = (b[1] - c[1]) * (a[0] - c[0]) + (c[0] - b[0]) * (a[1] - c[1])
    if abs(den) < 1e-10:
        return
    w0 = ((b[1] - c[1]) * (xx - c[0]) + (c[0] - b[0]) * (yy - c[1])) / den
    w1 = ((c[1] - a[1]) * (xx - c[0]) + (a[0] - c[0]) * (yy - c[1])) / den
    w2 = 1 - w0 - w1
    depth = a[2] * w0 + b[2] * w1 + c[2] * w2
    current_depth = depth_buffer[min_y:max_y + 1, min_x:max_x + 1]
    mask = (w0 >= -1e-8) & (w1 >= -1e-8) & (w2 >= -1e-8) & (depth > current_depth)
    texcoords = (uvs[0, :, None, None] * w0 + uvs[1, :, None, None] * w1
                 + uvs[2, :, None, None] * w2)
    u = np.clip(np.floor(texcoords[0]).astype(int), 0, atlas.shape[1] - 1)
    v = np.clip(np.floor(texcoords[1]).astype(int), 0, atlas.shape[0] - 1)
    pixels = atlas[v, u].copy()
    pixels[:, :, :3] = np.rint(pixels[:, :, :3] * shade).astype(np.uint8)
    mask &= pixels[:, :, 3] > 0
    target = buffer[min_y:max_y + 1, min_x:max_x + 1]
    target[mask] = pixels[mask]
    current_depth[mask] = depth[mask]


def render(name, servings, size=(260, 185)):
    model_name = name if servings == 4 else f"{name}_servings_{servings}"
    model = json.loads((ASSETS / "models/block" / f"{model_name}.json").read_text())
    atlas = np.array(Image.open(TEXTURES / f"{name}.png").convert("RGBA"))
    buffer = np.zeros((size[1], size[0], 4), dtype=np.uint8)
    depth = np.full((size[1], size[0]), -np.inf)
    for element in model["elements"]:
        x1, y1, z1 = element["from"]
        x2, y2, z2 = element["to"]
        faces = {
            "up": ([(x1, y2, z1), (x2, y2, z1), (x2, y2, z2), (x1, y2, z2)], 1.0),
            "east": ([(x2, y2, z1), (x2, y2, z2), (x2, y1, z2), (x2, y1, z1)], 0.78),
            "south": ([(x2, y2, z2), (x1, y2, z2), (x1, y1, z2), (x2, y1, z2)], 0.62),
        }
        for name_face, (vertices, shade) in faces.items():
            if name_face not in element["faces"]:
                continue
            u1, v1, u2, v2 = element["faces"][name_face]["uv"]
            uv = np.array([(u1, v1), (u2, v1), (u2, v2), (u1, v2)])
            projected = project(vertices, size, 11.6)
            for indices in [(0, 1, 2), (0, 2, 3)]:
                triangle(buffer, depth, projected[list(indices)], uv[list(indices)], atlas, shade)
    return Image.fromarray(buffer)


def main():
    image = Image.new("RGB", (1360, 1130), "#f2ebdc")
    draw = ImageDraw.Draw(image)
    ink, muted, line = "#342621", "#796456", "#d8c9b5"
    draw.text((40, 30), "LYCANITE DELIGHT", font=font(15, True), fill=muted)
    draw.text((40, 57), "Four feasts. Four visible servings.", font=font(35, True), fill=ink)
    draw.text((40, 111), "Shipped 16 × 16 atlases on the actual block-model geometry", font=font(18), fill=muted)
    x_start, x_step = 290, 263
    for column, servings in enumerate([4, 3, 2, 1]):
        x = x_start + column * x_step
        draw.text((x + 78, 169), f"{servings} serving{'s' if servings != 1 else ''}", font=font(18, True), fill=ink)
    for row, (name, title, subtitle) in enumerate(FEASTS):
        top = 206 + row * 216
        draw.line((40, top, 1320, top), fill=line, width=1)
        # Long feast names use two lines to keep the image columns spacious.
        words = title.split()
        title_lines = [" ".join(words[:-1]), words[-1]] if len(title) > 20 else [title]
        for i, text in enumerate(title_lines):
            draw.text((40, top + 57 + i * 29), text, font=font(22, True), fill=ink)
        detail_y = top + 68 + len(title_lines) * 29
        left, right = subtitle.split(" · ")
        draw.text((40, detail_y), left, font=font(14), fill=muted)
        draw.text((40, detail_y + 21), right, font=font(14), fill=muted)
        for column, servings in enumerate([4, 3, 2, 1]):
            x = x_start + column * x_step
            # A neutral ground shadow provides scale without obscuring model edges.
            draw.ellipse((x + 23, top + 119, x + 237, top + 171), fill="#e2d5c0")
            tile = render(name, servings)
            image.paste(tile, (x, top + 8), tile)
    draw.line((40, 1070, 1320, 1070), fill=line, width=1)
    draw.text((40, 1088), "Asset preview · nearest-neighbor atlas sampling · opaque tray and food faces",
              font=font(14), fill=muted)
    draw.text((1111, 1088), "4 → 3 → 2 → 1", font=font(16, True), fill=ink)
    OUT.parent.mkdir(parents=True, exist_ok=True)
    image.save(OUT)
    print(f"Rendered 16 feast states: {OUT}")


if __name__ == "__main__":
    main()
