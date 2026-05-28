#!/usr/bin/env bash
set -euo pipefail

echo "=== assembleRelease ==="
./gradlew assembleRelease --no-daemon --stacktrace

echo "Release build passed."
