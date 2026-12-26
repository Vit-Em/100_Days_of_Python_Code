#!/usr/bin/env python3
"""Writes the store metadata of v.6 in the fastlane layout (read by F-Droid and IzzyOnDroid; the same texts go to Google Play).

Usage: python3 -I make_fastlane.py [<app dir>]      (default data_paths.APP)
Source: <app>/materials/play_store/listing.md, one block per language ("## ru-RU" ...): app name, short description,
full description, changelog of the current versionCode (bold labels, in this order); graphics from <app>/materials.
Output (the folder is written again on every run): <app>/fastlane/metadata/android/<language>/
  title.txt, short_description.txt, full_description.txt, changelogs/<versionCode>.txt,
  images/icon.png, images/featureGraphic.png, images/phoneScreenshots/<n>.png (raw phone screenshots: status and navigation bar cut away)
Exit code 1 if a text is over its limit or a block is incomplete; missing graphics are listed as warnings.
"""
import pathlib
import re
import shutil
import sys

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent / "common"))  # -I drops the script dir
from data_paths import APP  # noqa: E402
from PIL import Image  # noqa: E402

LIMITS = {"title": 30, "short_description": 80, "full_description": 4000, "changelog": 500}  # Play limits (F-Droid allows the same or more)
FIELDS = ("title", "short_description", "full_description", "changelog")
# phone screenshots (materials/screenshots/store_masters, raw from the phone), one set of six per language, in this order
# (25.12.2026: each language shows its own UI; the Master's Word shot is not used)
SCREENSHOTS = {
    "ru-RU": ("main_screen_lm_ru.png", "game_translation_lm_ru.png", "badges_collection_ru.png",
              "progress_screen_lm_ru.png", "main_screen_nm_ru.png", "settings_lm_ru.png"),
    "en-US": ("main_screen_lm_en.png", "game_translation_lm_en.png", "badges_collection.png",
              "progress_screen_lm_en.png", "main_screen_nm_en.png", "settings_lm_en.png"),
    "de-DE": ("main_screen_lm_de.png", "game_translation_lm_de.png", "badges_collection_de.png",
              "progress_screen_lm_de.png", "main_screen_nm_de.png", "settings_nm_de.png"),
}
MAX_SCREENSHOTS = 8  # Google Play: up to 8 phone screenshots per language
# Play wants the long side at most twice the short one; a raw phone screenshot (1080 x 2340) is longer: its status bar and
# navigation bar are cut away (measured on the Mi 9T Pro: 70 and 130 of 2340 px; the same shares fit a 720 x 1560 screen recording)
STATUS_BAR, NAV_BAR = 70 / 2340, 130 / 2340


def blocks(text):
    """listing.md -> {language: {field: text}}."""
    out = {}
    for lang, body in re.findall(r"^## ([a-z]{2}-[A-Z]{2})\n(.*?)(?=^---|^## |\Z)", text, re.M | re.S):
        parts = re.split(r"^\*\*[^*\n]+\*\*\n", body, flags=re.M)[1:]  # text after each bold label
        out[lang] = dict(zip(FIELDS, (p.strip() for p in parts)))
    return out


def store_copy(src, dst):
    """Copies an image as PNG; a phone screenshot longer than 2:1 loses its status bar and navigation bar."""
    with Image.open(src) as im:
        w, h = im.size
        if h > 2 * w:
            im = im.crop((0, round(h * STATUS_BAR), w, h - round(h * NAV_BAR)))
            assert im.size[1] <= 2 * w, f"{src.name}: still longer than 2:1 after the cut ({im.size})"
        im.save(dst, "PNG", optimize=True)  # keeps alpha (the icon is transparent)


def version_code(app):
    m = re.search(r"versionCode = (\d+)", (app / "app" / "build.gradle.kts").read_text(encoding="utf-8"))
    return m.group(1)


def make(app):
    texts = blocks((app / "materials" / "play_store" / "listing.md").read_text(encoding="utf-8"))
    code, errors, warnings = version_code(app), [], []
    out = app / "fastlane" / "metadata" / "android"
    shutil.rmtree(out, ignore_errors=True)
    for lang, t in texts.items():
        missing = [f for f in FIELDS if not t.get(f)]
        if missing:
            errors.append(f"{lang}: no {', '.join(missing)} in listing.md")
            continue
        for field, limit in LIMITS.items():
            if len(t[field]) > limit:
                errors.append(f"{lang}: {field} {len(t[field])} characters, limit {limit}: {t[field][:60]!r}...")
        d = out / lang
        (d / "changelogs").mkdir(parents=True)
        for field in FIELDS[:3]:
            (d / f"{field}.txt").write_text(t[field] + "\n", encoding="utf-8")
        (d / "changelogs" / f"{code}.txt").write_text(t["changelog"] + "\n", encoding="utf-8")
        images = [(app / "materials" / "play_store" / "play_store_icon_512.png", d / "images" / "icon.png"),
                  (app / "materials" / "play_store" / f"feature_graphic_{lang}.png", d / "images" / "featureGraphic.png")]
        wanted = SCREENSHOTS.get(lang, ())
        shots = [s for s in wanted if (app / "materials" / "screenshots" / "store_masters" / s).exists()]
        warnings += [f"{lang}: screenshot {s} missing" for s in wanted if s not in shots]
        images += [(app / "materials" / "screenshots" / "store_masters" / s, d / "images" / "phoneScreenshots" / f"{n}.png") for n, s in enumerate(shots, 1)]
        if len(shots) > MAX_SCREENSHOTS:
            errors.append(f"{lang}: {len(shots)} screenshots, Google Play takes {MAX_SCREENSHOTS}")
        for src, dst in images:
            if src.exists():
                dst.parent.mkdir(parents=True, exist_ok=True)
                store_copy(src, dst)
            else:
                warnings.append(f"{lang}: {src.name} missing")
    if "en-US" not in texts:
        errors.append("en-US block missing (F-Droid falls back to it)")
    return texts, code, errors, warnings


def self_check():
    t = blocks("## en-US\n\n**A**\nname\n\n**B**\nshort\n\n**C**\nline 1\n\nline 2\n\n**D**\nnew\n\n---\n## de-DE\n**A**\nx\n")
    assert t["en-US"] == {"title": "name", "short_description": "short", "full_description": "line 1\n\nline 2", "changelog": "new"}
    assert t["de-DE"] == {"title": "x"}


if __name__ == "__main__":
    self_check()
    app = pathlib.Path(sys.argv[1]) if len(sys.argv) > 1 else APP
    texts, code, errors, warnings = make(app)
    print(f"fastlane metadata: {', '.join(texts)}; versionCode {code} -> {app / 'fastlane' / 'metadata' / 'android'}")
    for w in warnings:
        print("  warning:", w)
    for e in errors:
        print("  ERROR:", e)
    sys.exit(1 if errors else 0)
