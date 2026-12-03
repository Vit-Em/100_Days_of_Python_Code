#!/bin/bash
# Usage: scripts/git_commit_local.sh "commit message"
set -euo pipefail

# --- Configuration ---
SOURCE_DIR="/home/oem/Data/Projects/100_Days/031/v.6.0.0-kt"
TARGET_REPO="/home/oem/Archive/Git/100_Days_of_Python_Code/031 - Flash-Cards App - Capstone Project"
TARGET_DIR="${TARGET_REPO}/v.6.0.0-kt"
COMMIT_MSG="${1:?Usage: $0 \"commit message\"}"

echo "--- Starting Intelligent Local Commit (Target: v.6.0.0-kt) ---"

# 1. Sync files to the Target Subdirectory
echo "Syncing files to $TARGET_DIR..."
mkdir -p "$TARGET_DIR"
# source_code_py lives unzipped in the repo, zipped here; exclusion keeps --delete off it.
if command -v rsync >/dev/null; then
    rsync -a --delete \
        --exclude=".gradle" \
        --exclude=".idea" \
        --exclude="build" \
        --exclude="app/build" \
        --exclude="local.properties" \
        --exclude="/dictionaries" --exclude="*.jks" --exclude="*.keystore" \
        --exclude="_archive.keep.ignore" \
        --exclude=".git" \
        --exclude="materials/source_code_py" \
        --exclude="materials/source_code_py.zip" \
        "$SOURCE_DIR/" "$TARGET_DIR/"
else
    # No rsync (e.g. inside the Android Studio Flatpak): remove git-tracked files that
    # no longer exist in the source (recoverable from history), then copy everything over.
    (cd "$TARGET_DIR" && git ls-files -z . | while IFS= read -r -d '' f; do
        case "$f" in materials/source_code_py/*) continue ;; esac
        [ -e "$SOURCE_DIR/$f" ] || rm -f -- "$f"
    done)
    tar -C "$SOURCE_DIR" \
        --exclude=./.gradle --exclude=./.idea --exclude=./build --exclude=./app/build \
        --exclude=./local.properties --exclude=./_archive.keep.ignore --exclude=./.git \
        --exclude=./materials/source_code_py.zip \
        --exclude=./dictionaries --exclude='*.jks' --exclude='*.keystore' \
        -cf - . | tar -C "$TARGET_DIR" -xf -
fi

# 2. Git Operations in the Target Repo
echo "Performing Git Operations in $TARGET_REPO..."
cd "$TARGET_REPO" || { echo "Error: Could not enter target repo"; exit 1; }

if ! git show-ref --verify --quiet refs/heads/v.6.0.0-kt; then
    echo "Creating new branch v.6.0.0-kt..."
    git checkout -b v.6.0.0-kt
else
    git checkout v.6.0.0-kt
fi

# Only stage this project folder; the parent repo has unrelated changes.
git add -A -- v.6.0.0-kt
git commit -m "$COMMIT_MSG"

echo "--- Local Commit Complete ---"
