#!/bin/bash
# Crops phone screenshots for Google Play (long side <= 2x short side) and saves them as PNG.
# Removes the status bar (clock, carrier, notifications) and the navigation bar.
# Defaults fit the Xiaomi Mi 9T Pro (1080x2340): top 96 px, bottom 131 px -> 1080x2113.
# Usage: scripts/crop_store_screenshots.sh [top_px] [bottom_px]
set -euo pipefail

PROJECT="$(cd "$(dirname "$0")/.." && pwd)"
SRC="$PROJECT/materials/screenshots"
OUT="$SRC/play_store"
TOP="${1:-96}"
BOTTOM="${2:-131}"

mkdir -p "$OUT"
for f in "$SRC"/*.jpg "$SRC"/*.jpeg "$SRC"/*.png; do
    [ -e "$f" ] || continue
    name="$(basename "${f%.*}")"
    ffmpeg -loglevel error -y -i "$f" -vf "crop=iw:ih-$TOP-$BOTTOM:0:$TOP" "$OUT/$name.png"
    size="$(ffprobe -v error -select_streams v:0 -show_entries stream=width,height -of csv=s=x:p=0 "$OUT/$name.png")"
    w="${size%x*}"; h="${size#*x}"
    ok=$([ $((h)) -le $((2 * w)) ] && [ $((w)) -le $((2 * h)) ] && echo "OK for Play" || echo "ratio too large")
    echo "$name.png  $size  $ok"
done
