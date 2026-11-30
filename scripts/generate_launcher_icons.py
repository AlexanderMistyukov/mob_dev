#!/usr/bin/env python3
"""Generate grade-list launcher PNGs for legacy Android launchers (Pillow required)."""
from pathlib import Path
from PIL import Image, ImageDraw
import math

ROOT = Path(__file__).resolve().parents[1] / "androidApp" / "src" / "main" / "res"
DENSITIES = {
    "mdpi": 48,
    "hdpi": 72,
    "xhdpi": 96,
    "xxhdpi": 144,
    "xxxhdpi": 192,
}


def render(size: int) -> Image.Image:
    scale = 4
    n = size * scale
    image = Image.new("RGBA", (n, n), (38, 50, 115, 255))
    draw = ImageDraw.Draw(image)

    # A white grade sheet on a dark blue field.
    draw.rounded_rectangle(
        (int(n * .24), int(n * .14), int(n * .76), int(n * .87)),
        radius=int(n * .055),
        fill=(255, 253, 248, 255),
    )
    # Header and subtle ruled rows.
    draw.rounded_rectangle(
        (int(n * .33), int(n * .23), int(n * .67), int(n * .27)),
        radius=int(n * .012),
        fill=(82, 100, 158, 255),
    )
    for y, right in ((.72, .68), (.79, .59)):
        draw.rounded_rectangle(
            (int(n * .33), int(n * y), int(n * right), int(n * (y + .025))),
            radius=int(n * .01),
            fill=(170, 181, 216, 255),
        )

    # Five-point gold star.
    cx, cy = n * .5, n * .48
    outer, inner = n * .19, n * .083
    points = []
    for index in range(10):
        angle = -math.pi / 2 + index * math.pi / 5
        radius = outer if index % 2 == 0 else inner
        points.append((cx + math.cos(angle) * radius, cy + math.sin(angle) * radius))
    draw.polygon(points, fill=(242, 184, 75, 255))

    # Five small score indicators below the star.
    for index in range(5):
        x = int(n * (.35 + index * .075))
        draw.rounded_rectangle(
            (x, int(n * .64), x + int(n * .035), int(n * .675)),
            radius=int(n * .009),
            fill=(82, 100, 158, 255),
        )

    return image.resize((size, size), Image.Resampling.LANCZOS)


def main() -> None:
    for density, size in DENSITIES.items():
        directory = ROOT / f"mipmap-{density}"
        directory.mkdir(parents=True, exist_ok=True)
        image = render(size)
        for name in ("ic_launcher.png", "ic_launcher_round.png"):
            image.save(directory / name, format="PNG", optimize=True)
        print(f"Generated {density}: {size}x{size}")


if __name__ == "__main__":
    main()
