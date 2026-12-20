#!/usr/bin/env python3
"""Validate and render the four Archaeologist reward item matrices."""

from __future__ import annotations

import json
from pathlib import Path

from PIL import Image


ROOT = Path(__file__).resolve().parents[2]
HERE = Path(__file__).parent
ATLAS = ROOT / "core/src/main/assets/sprites/items.png"
BASE = 2032  # ItemSpriteSheet.xy(1, 128), the final unused atlas row.
MATRICES = [
    "holy_punisher_sword.matrix.txt",
    "throat_spray.matrix.txt",
    "salt.matrix.txt",
    "waltz_crown.matrix.txt",
]


def load_matrix(path: Path, palette: dict[str, tuple[int, int, int, int]]) -> Image.Image:
    rows = [line.strip() for line in path.read_text(encoding="utf-8").splitlines() if line.strip()]
    if len(rows) != 16 or any(len(row) != 16 for row in rows):
        raise ValueError(f"{path.name}: expected exactly sixteen 16-character rows")
    unknown = sorted({pixel for row in rows for pixel in row if pixel not in palette})
    if unknown:
        raise ValueError(f"{path.name}: unknown palette symbols: {unknown}")
    tile = Image.new("RGBA", (16, 16))
    tile.putdata([palette[pixel] for row in rows for pixel in row])
    return tile


palette_data = json.loads((HERE / "palette.json").read_text(encoding="utf-8"))
palette = {symbol: tuple(color) for symbol, color in palette_data.items()}
tiles = [load_matrix(HERE / name, palette) for name in MATRICES]

atlas = Image.open(ATLAS).convert("RGBA")
for index, tile in enumerate(tiles):
    atlas_index = BASE + index
    x = (atlas_index % 16) * 16
    y = (atlas_index // 16) * 16
    atlas.paste(tile, (x, y))
atlas.save(ATLAS)

preview = Image.new("RGBA", (len(tiles) * 16, 16), (25, 23, 31, 255))
for index, tile in enumerate(tiles):
    preview.alpha_composite(tile, (index * 16, 0))
preview.resize((len(tiles) * 128, 128), Image.Resampling.NEAREST).save(HERE / "preview.png")

print(f"patched {len(tiles)} Archaeologist reward matrices in {ATLAS}")
print(f"preview: {HERE / 'preview.png'}")
