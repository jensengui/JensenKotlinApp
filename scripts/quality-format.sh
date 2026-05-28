#!/usr/bin/env bash
set -euo pipefail

echo "=== ktlintFormat ==="
./gradlew ktlintFormat --no-daemon --stacktrace

echo "Kotlin formatting completed."
