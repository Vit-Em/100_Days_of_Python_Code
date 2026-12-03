"""Builds the Play feature graphics (1024x500, no alpha) from the app icon and badge SVGs.
Run: python3 -I scripts/make_feature_graphic.py"""
import pathlib, re, subprocess

root = pathlib.Path(__file__).resolve().parent.parent / "materials"
art, out = root / "img_assets", root / "play_store"


def nested(path, x, y, w, h):
    """The drawing of an SVG file as a positioned <svg> element."""
    text = path.read_text(encoding="utf-8")
    tag = re.search(r"<svg\b[^>]*>", text, re.S)
    box = re.search(r'viewBox="([^"]+)"', tag.group(0)).group(1)
    body = text[tag.end():text.rindex("</svg>")]
    return f'<svg x="{x}" y="{y}" width="{w}" height="{h}" viewBox="{box}">{body}</svg>'


def badge(number, x, y, w):
    path = next((art / "Badges").glob(f"badge-{number:03d}-*.svg"))
    return nested(path, x, y, w, round(w * 600 / 512))


TEXTS = {
    "ru-RU": ("Флэш-Карточки", "Немецкий и английский", "Свайп · Уровни · 101 значок"),
    "en-US": ("Flash Cards", "German and English words", "Swipe · Level up · 101 badges"),
    "de-DE": ("Flashkarten", "Deutsch und Englisch", "Wischen · Aufsteigen · 101 Abzeichen"),
}

for locale, (title, line1, line2) in TEXTS.items():
    size = 54 if len(title) > 12 else 66
    svg = f"""<svg xmlns="http://www.w3.org/2000/svg" width="1024" height="500" viewBox="0 0 1024 500">
<rect width="1024" height="500" fill="#B0DFCB"/>
<circle cx="800" cy="250" r="300" fill="#8FBCA8" opacity="0.55"/>
<clipPath id="tile"><circle cx="135" cy="140" r="76"/></clipPath>
<g clip-path="url(#tile)">{nested(art / "FlashCards_app_icon.svg", 59, 64, 152, 152)}</g>
<g font-family="Lato, Roboto, DejaVu Sans" fill="#2B2F3A">
<text x="60" y="306" font-size="{size}" font-weight="900">{title}</text>
<text x="62" y="360" font-size="31" font-weight="700" fill="#2F5A40">{line1}</text>
<text x="62" y="408" font-size="25">{line2}</text>
</g>
{badge(4, 560, 52, 170)}{badge(50, 790, 40, 170)}{badge(10, 655, 222, 215)}
</svg>"""
    png = out / f"feature_graphic_{locale}.png"
    rgba = subprocess.run(["rsvg-convert", "-w", "1024", "-h", "500"], input=svg.encode(), capture_output=True, check=True).stdout
    subprocess.run(["ffmpeg", "-loglevel", "error", "-y", "-i", "pipe:0", "-pix_fmt", "rgb24", str(png)], input=rgba, check=True)
    print(png.name, png.stat().st_size, "bytes")
