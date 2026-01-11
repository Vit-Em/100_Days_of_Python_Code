#!/bin/bash

# --- Configuration ---
SOURCE_DIR="/home/oem/Dokumente/_Python/100_Days/031/v.6.0.0-kt"
TARGET_REPO="/home/oem/Dokumente/Git/100_Days_of_Python_Code/031 - Flash-Cards App - Capstone Project"
TARGET_DIR="${TARGET_REPO}/v.6.0.0-kt"
# We don't have status_reports.md yet, using a default message
COMMIT_MSG="v.6.0.0-kt: Native Kotlin port commit - UI refined, Drip-Feed robustified, Levels implemented"

echo "--- Starting Intelligent Local Commit (Target: v.6.0.0-kt) ---"

# 1. Sync files to the Target Subdirectory
echo "Syncing files to $TARGET_DIR..."
mkdir -p "$TARGET_DIR"
rsync -av --delete \
    --exclude=".gradle" \
    --exclude=".idea" \
    --exclude="build" \
    --exclude="app/build" \
    --exclude="local.properties" \
    --exclude="_archive.keep.ignore" \
    --exclude=".git" \
    "$SOURCE_DIR/" "$TARGET_DIR/"

# 2. Git Operations in the Target Repo
echo "Performing Git Operations in $TARGET_REPO..."
cd "$TARGET_REPO" || { echo "Error: Could not enter target repo"; exit 1; }

# Check if branch exists, if not create it
if ! git show-ref --verify --quiet refs/heads/v.6.0.0-kt; then
    echo "Creating new branch v.6.0.0-kt..."
    git checkout -b v.6.0.0-kt
else
    echo "Switching to branch v.6.0.0-kt..."
    git checkout v.6.0.0-kt
fi

git add .
git commit -m "$COMMIT_MSG"

echo "--- Local Commit Complete ---"
