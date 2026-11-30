#!/bin/bash
# Usage: scripts/git_commit_local.sh "commit message"
set -euo pipefail
command -v rsync >/dev/null || { echo "Error: rsync missing (sudo apt install rsync)"; exit 1; }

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
rsync -a --delete \
    --exclude=".gradle" \
    --exclude=".idea" \
    --exclude="build" \
    --exclude="app/build" \
    --exclude="local.properties" \
    --exclude="_archive.keep.ignore" \
    --exclude=".git" \
    --exclude="materials/source_code_py" \
    --exclude="materials/source_code_py.zip" \
    "$SOURCE_DIR/" "$TARGET_DIR/"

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
