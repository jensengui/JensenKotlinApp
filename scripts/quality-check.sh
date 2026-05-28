#!/usr/bin/env bash
set -euo pipefail

echo "=== ktlintCheck ==="
./gradlew ktlintCheck --no-daemon --stacktrace

echo "Quality checks passed."
