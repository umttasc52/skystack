from pathlib import Path
from PIL import Image

ROOT = Path("app/src/main/assets/game")
IMAGE_DIR = ROOT / "images"
targets = [
    IMAGE_DIR / "atlases" / "ui_atlas.png",
    IMAGE_DIR / "atlases" / "score_atlas.png",
    IMAGE_DIR / "bg_menu.png",
    IMAGE_DIR / "bg_game.png",
    IMAGE_DIR / "progress_bar.png",
]
for source in targets:
    if not source.exists():
        raise FileNotFoundError(source)
    destination = source.with_suffix(".webp")
    with Image.open(source) as image:
        image.save(destination, "WEBP", quality=84, method=6)
    if destination.stat().st_size >= source.stat().st_size:
        destination.unlink(missing_ok=True)
        raise RuntimeError(f"WebP did not reduce file size: {source}")
    print(f"{source}: {source.stat().st_size} -> {destination.stat().st_size} bytes")

replacements = {
    "ui_atlas.png": "ui_atlas.webp",
    "score_atlas.png": "score_atlas.webp",
    "bg_menu.png": "bg_menu.webp",
    "bg_game.png": "bg_game.webp",
    "progress_bar.png": "progress_bar.webp",
}
for path in ROOT.rglob("*"):
    if not path.is_file() or path.suffix.lower() not in {".js", ".html", ".css", ".json"}:
        continue
    try:
        text = path.read_text(encoding="utf-8")
    except UnicodeDecodeError:
        continue
    updated = text
    for old, new in replacements.items():
        updated = updated.replace(old, new)
    if updated != text:
        path.write_text(updated, encoding="utf-8")

for source in targets:
    source.unlink()
