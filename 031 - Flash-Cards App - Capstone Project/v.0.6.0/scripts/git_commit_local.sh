#!/bin/bash

# --- Configuration ---
SOURCE_DIR="/home/oem/Dokumente/_Python/100_Days/031/v.0.6.0"
TARGET_REPO="/home/oem/Dokumente/Git/100_Days_of_Python_Code/031 - Flash-Cards App - Capstone Project"
TARGET_DIR="${TARGET_REPO}/v.0.6.0"
STATUS_FILE="${SOURCE_DIR}/materials/status_reports.md"

echo "--- Starting Intelligent Local Commit (Target: v.0.6.0) ---"

# 1. Extract the last entry from status_reports.md
# We look for the last occurrence of '---' and take everything after it.
# We then strip Markdown headers and empty lines to form a clean commit message.
COMMIT_MSG=$(awk '/---/{content=""} {content=content ORS $0} END{print content}' "$STATUS_FILE" | \
             sed 's/^#.*//g' | \
             sed 's/^---//g' | \
             awk 'NF' | \
             head -c 2000)

if [ -z "$COMMIT_MSG" ]; then
    COMMIT_MSG="v.0.6.0: Regular update (Status report entry not found)"
fi

echo "Extracted Commit Message:"
echo "-----------------------------------"
echo "$COMMIT_MSG"
echo "-----------------------------------"

# 2. Sync files to the Target Subdirectory
echo "Syncing files to $TARGET_DIR..."
mkdir -p "$TARGET_DIR"
rsync -av --delete \
    --exclude=".venv" \
    --exclude="__pycache__" \
    --exclude=".ruff_cache" \
    --exclude=".buildozer" \
    --exclude="_archive.keep" \
    --exclude="_logs" \
    --exclude=".scannerwork" \
    --exclude="tempt" \
    --exclude="bin" \
    --exclude=".env" \
    --exclude=".git" \
    "$SOURCE_DIR/" "$TARGET_DIR/"

# 3. Git Operations in the Target Repo
echo "Performing Git Commit in $TARGET_REPO..."
cd "$TARGET_REPO" || { echo "Error: Could not enter target repo"; exit 1; }

git add .
git commit -m "$COMMIT_MSG"

echo "--- Local Commit Complete ---"