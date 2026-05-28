#!/usr/bin/env bash
set -euo pipefail

FORBIDDEN_PATTERN='(^\.idea/|^\.claude/|^\.kotlin/|^\.gradle/|(^|/)build/|local.properties$|\.class$|\.dex$|\.jar$)'
FORBIDDEN=$(git ls-files | grep -E "$FORBIDDEN_PATTERN" | grep -v '^gradle/wrapper/gradle-wrapper.jar$' || true)

if [ -n "$FORBIDDEN" ]; then
  echo "Forbidden tracked files found:"
  echo "$FORBIDDEN"
  exit 1
fi

echo "No forbidden tracked files."
