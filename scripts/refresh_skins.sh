#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
python3 scripts/download_skins.py --force
python3 scripts/generate_resources.py
echo "Skins refreshed. Commit the updated PNGs and skins.json."
