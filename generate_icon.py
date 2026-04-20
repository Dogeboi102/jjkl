#!/usr/bin/env python3
"""
Generates a simple but evocative 64x64 spell icon for Malevolent Shrine.
Run this from the project root:
  python3 generate_icon.py

The icon uses only stdlib + a minimal Pillow call. If you have Pillow installed:
  pip install Pillow && python3 generate_icon.py
"""

try:
    from PIL import Image, ImageDraw, ImageFilter
    import math

    SIZE = 64
    img = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    draw = ImageDraw.Draw(img)

    cx, cy = SIZE // 2, SIZE // 2

    # Dark void background circle
    draw.ellipse([4, 4, SIZE - 4, SIZE - 4], fill=(10, 0, 20, 230))

    # Purple-black shrine boundary ring
    draw.arc([2, 2, SIZE - 2, SIZE - 2], 0, 360, fill=(90, 0, 130, 255), width=3)
    draw.arc([8, 8, SIZE - 8, SIZE - 8], 0, 360, fill=(140, 0, 200, 180), width=1)

    # Cross-slash marks (Sukuna's double slash = Cleave + Dismantle)
    slash_color = (220, 50, 50, 230)
    # Diagonal slash 1
    draw.line([(18, 12), (48, 52)], fill=slash_color, width=3)
    # Diagonal slash 2 (perpendicular)
    draw.line([(48, 12), (18, 52)], fill=slash_color, width=3)

    # Cursed energy glow dots around the ring
    for i in range(12):
        angle = math.radians(i * 30)
        r = 26
        x = int(cx + r * math.cos(angle))
        y = int(cy + r * math.sin(angle))
        dot_color = (200, 100, 255, 200) if i % 3 == 0 else (100, 0, 180, 150)
        dot_r = 2 if i % 3 == 0 else 1
        draw.ellipse([x - dot_r, y - dot_r, x + dot_r, y + dot_r], fill=dot_color)

    # Center mark - cursed energy core
    draw.ellipse([cx - 4, cy - 4, cx + 4, cy + 4], fill=(255, 80, 80, 255))
    draw.ellipse([cx - 2, cy - 2, cx + 2, cy + 2], fill=(255, 220, 220, 255))

    # Apply slight glow via blur on a separate layer
    glow = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    gd = ImageDraw.Draw(glow)
    gd.ellipse([cx - 8, cy - 8, cx + 8, cy + 8], fill=(180, 0, 255, 80))
    glow = glow.filter(ImageFilter.GaussianBlur(radius=3))
    img = Image.alpha_composite(img, glow)

    out_path = "src/main/resources/assets/malevolent_shrine/textures/spell_icons/malevolent_shrine.png"
    img.save(out_path)
    print(f"Icon saved to {out_path}")

except ImportError:
    print("Pillow not installed. Place your own 64x64 PNG at:")
    print("  src/main/resources/assets/malevolent_shrine/textures/spell_icons/malevolent_shrine.png")
    print("The file MUST exist for the spell icon to render in-game.")
    print("You can use any dark/purple themed 64x64 transparent PNG.")
