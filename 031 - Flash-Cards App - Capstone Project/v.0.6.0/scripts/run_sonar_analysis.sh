#!/bin/bash

# 🚀 SonarQube Analysis Script for FlashCards v.0.6.0
# Adapted for local Flatpak SonarScanner installation

# --- 1. Configuration ---
# Fixed path to sonar-scanner (Verified Flatpak installation)
SONAR_SCANNER_BASE="/home/oem/.var/app/org.sonarqube.SonarQube/sonar-scanner-5.0.1.3006-linux"
SONAR_SCANNER_PATH="${SONAR_SCANNER_BASE}/bin/sonar-scanner"

# Get script directory and project root
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$SCRIPT_DIR"

# Change to project root to ensure correct paths
cd "$PROJECT_ROOT" || exit 1

# --- 2. Load Environment ---
if [ -f ".env" ]; then
    # Load .env vars, ignoring comments
    export $(grep -v '^#' .env | xargs)
    echo "✅ Loaded configuration from .env"
else
    echo "❌ .env file not found. Please ensure .env exists in the project root."
    exit 1
fi

# --- 3. Validate Credentials ---
# Map FlashCards specific .env variables to script variables
# Using 'Sonar_Qube_Token' as defined in your .env
TOKEN="${Sonar_Qube_Token}"
HOST="${SONAR_HOST_URL:-http://localhost:9300}"
PROJECT_KEY="${SQ_Project_key:-FlashCards}"

if [ -z "$TOKEN" ]; then
    echo "❌ Token not found. Please ensure 'Sonar_Qube_Token' is set in your .env file."
    exit 1
fi

# --- 4. Check Scanner ---
if [ ! -f "$SONAR_SCANNER_PATH" ]; then
    echo "❌ SonarQube scanner not found at: $SONAR_SCANNER_PATH"
    echo "   Please check your Flatpak installation path."
    exit 1
fi

echo "🚀 Starting SonarQube analysis..."
echo "📊 Project: $PROJECT_KEY"
echo "🔗 Host: $HOST"
echo "📂 Root: $PROJECT_ROOT"

# --- 5. Run Analysis ---
# We skip pytest/coverage generation as it is not currently configured for this project.
# We pass the token directly via -Dsonar.token (modern replacement for sonar.login)

"$SONAR_SCANNER_PATH" \
  -Dsonar.token="$TOKEN" \
  -Dsonar.host.url="$HOST" \
  -Dsonar.projectKey="$PROJECT_KEY"

# --- 6. Report Status ---
if [ $? -eq 0 ]; then
    echo ""
    echo "✅ Analysis complete! Check results at: $HOST/dashboard?id=$PROJECT_KEY"
else
    echo ""
    echo "❌ Analysis failed. Check the logs above for details."
    exit 1
fi
