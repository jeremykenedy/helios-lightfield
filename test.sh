#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "$0")" && pwd)"
cd "$ROOT"
python3 -m unittest discover -s tests -p test_shader_interface.py
bash scripts/test-python-coverage.sh
bash scripts/test-coverage.sh
