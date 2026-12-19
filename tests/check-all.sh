#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
node tests/run.cjs
node tests/reload42.cjs
python3 -B server/test_api.py
python3 -B server/test_upgrade.py
python3 -B server/test_six.py
python3 -B tests/download.py
