#!/usr/bin/env bash
set -euo pipefail

echo "=== assembleDebug ==="
./gradlew assembleDebug --no-daemon --stacktrace

echo "=== test ==="
./gradlew test --no-daemon --stacktrace

echo "=== lintDebug ==="
./gradlew lintDebug --no-daemon --stacktrace

echo "CI checks passed."
