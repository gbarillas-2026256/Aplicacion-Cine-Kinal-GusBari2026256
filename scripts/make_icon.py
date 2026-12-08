#!/usr/bin/env python3
"""Genera scripts/cine_kinal_logo.ico a partir del logo PNG del proyecto.

El logo original es vertical (456x547), asi que se centra en un lienzo
cuadrado transparente antes de generar las resoluciones del ICO.
"""
from pathlib import Path

from PIL import Image

ROOT = Path(__file__).resolve().parent.parent
SOURCE = ROOT / "src/main/resources/org/cinekinal/system/resources/imagenes/eva/cine_kinal_logo.png"
TARGET = ROOT / "scripts/cine_kinal_logo.ico"
SIZES = [(16, 16), (24, 24), (32, 32), (48, 48), (64, 64), (128, 128), (256, 256)]


def main() -> None:
    image = Image.open(SOURCE).convert("RGBA")
    side = max(image.width, image.height)
    canvas = Image.new("RGBA", (side, side), (0, 0, 0, 0))
    offset = ((side - image.width) // 2, (side - image.height) // 2)
    canvas.paste(image, offset, image)
    canvas.save(TARGET, format="ICO", sizes=SIZES)
    print(f"Icono generado: {TARGET} ({TARGET.stat().st_size} bytes)")


if __name__ == "__main__":
    main()
