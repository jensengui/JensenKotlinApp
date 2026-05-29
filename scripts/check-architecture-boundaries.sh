#!/usr/bin/env bash
set -euo pipefail

BASE_DIR="$(cd "$(dirname "$0")/.." && pwd)"
cd "$BASE_DIR"

PASSED=0
FAILED=0
VIOLATIONS=""

check_rule() {
    local rule_name="$1"
    local pattern="$2"
    local search_path="$3"
    local exclude_pattern="${4:-}"

    local result
    if [ -n "$exclude_pattern" ]; then
        result=$(grep -rn "$pattern" $search_path 2>/dev/null | grep -v "$exclude_pattern" || true)
    else
        result=$(grep -rn "$pattern" $search_path 2>/dev/null || true)
    fi

    if [ -n "$result" ]; then
        FAILED=$((FAILED + 1))
        VIOLATIONS="${VIOLATIONS}\n=== FAIL: ${rule_name} ===\n${result}\n"
        echo "  FAIL: ${rule_name}"
    else
        PASSED=$((PASSED + 1))
        echo "  PASS: ${rule_name}"
    fi
}

echo "=== Architecture Boundary Check ==="
echo ""

# ── Rule 1: feature must not import data or app ──────────────────────
echo "[Rule 1] feature → data / app (forbidden)"
check_rule \
    "feature imports data" \
    "com\.example\.jensenkotlinapp\.data\." \
    "feature/*/src/main/" \
    ""

check_rule \
    "feature imports app" \
    "com\.example\.jensenkotlinapp\.app" \
    "feature/*/src/main/" \
    ""

# ── Rule 2: domain must not import Android/Retrofit/Room/Hilt/DataStore ─
echo "[Rule 2] domain → Android / Retrofit / Room / Hilt / DataStore (forbidden)"
check_rule \
    "domain imports android" \
    "^import android\." \
    "domain/*/src/main/" \
    ""

check_rule \
    "domain imports retrofit" \
    "^import retrofit2\." \
    "domain/*/src/main/" \
    ""

check_rule \
    "domain imports okhttp" \
    "^import okhttp3\." \
    "domain/*/src/main/" \
    ""

check_rule \
    "domain imports room" \
    "^import androidx\.room\." \
    "domain/*/src/main/" \
    ""

check_rule \
    "domain imports hilt" \
    "^import dagger\.hilt\." \
    "domain/*/src/main/" \
    ""

check_rule \
    "domain imports datastore" \
    "^import androidx\.datastore\." \
    "domain/*/src/main/" \
    ""

check_rule \
    "domain imports javax.inject" \
    "^import javax\.inject\." \
    "domain/*/src/main/" \
    ""

# ── Rule 3: data must not import feature or app ──────────────────────
echo "[Rule 3] data → feature / app (forbidden)"
check_rule \
    "data imports feature" \
    "com\.example\.jensenkotlinapp\.feature\." \
    "data/*/src/main/" \
    ""

check_rule \
    "data imports app" \
    "com\.example\.jensenkotlinapp\.app" \
    "data/*/src/main/" \
    ""

# ── Rule 4: core must not import app / feature / domain / data ──────
echo "[Rule 4] core → app / feature / domain / data (forbidden)"
check_rule \
    "core imports app" \
    "com\.example\.jensenkotlinapp\.app" \
    "core/*/src/main/" \
    ""

check_rule \
    "core imports feature" \
    "com\.example\.jensenkotlinapp\.feature\." \
    "core/*/src/main/" \
    ""

check_rule \
    "core imports domain" \
    "com\.example\.jensenkotlinapp\.domain\." \
    "core/*/src/main/" \
    ""

check_rule \
    "core imports data" \
    "com\.example\.jensenkotlinapp\.data\." \
    "core/*/src/main/" \
    ""

# ── Rule 5: ViewModel must not import implementation details ────────
echo "[Rule 5] ViewModel → RepositoryImpl / DTO / Entity / NetworkResult / DAO / Database / Retrofit / Room (forbidden)"

check_rule \
    "ViewModel imports RepositoryImpl" \
    "RepositoryImpl" \
    "feature/*/src/main/" \
    ""

check_rule \
    "ViewModel imports NetworkResult" \
    "NetworkResult" \
    "feature/*/src/main/" \
    ""

check_rule \
    "ViewModel imports .Dto" \
    "\.Dto" \
    "feature/*/src/main/" \
    ""

check_rule \
    "ViewModel imports .Entity" \
    "\.Entity" \
    "feature/*/src/main/" \
    ""

check_rule \
    "ViewModel imports ContentDao" \
    "ContentDao" \
    "feature/*/src/main/" \
    ""

check_rule \
    "ViewModel imports JensenDatabase" \
    "JensenDatabase" \
    "feature/*/src/main/" \
    ""

check_rule \
    "ViewModel imports retrofit" \
    "^import retrofit2\." \
    "feature/*/src/main/" \
    ""

check_rule \
    "ViewModel imports room" \
    "^import androidx\.room\." \
    "feature/*/src/main/" \
    ""

# ── Rule 6: Screen / Route must not import implementation details ───
echo "[Rule 6] Screen / Route → DTO / Entity / NetworkResult / RepositoryImpl / DataSource (forbidden)"

for pattern in "\.Dto" "\.Entity" "NetworkResult" "RepositoryImpl" "ContentDao" "JensenDatabase" "ContentRemoteDataSource" "ContentLocalDataSource" "FakeContentDataSource" "RoomContentLocalDataSource" "RetrofitContentRemoteDataSource" "FakeAuthRepository" "AuthRepository"; do
    check_rule \
        "Screen/Route imports ${pattern}" \
        "${pattern}" \
        "feature/*/src/main/" \
        ""
done

check_rule \
    "Screen/Route imports retrofit" \
    "^import retrofit2\." \
    "feature/*/src/main/" \
    ""

check_rule \
    "Screen/Route imports room" \
    "^import androidx\.room\." \
    "feature/*/src/main/" \
    ""

# ── Rule 7: Token must not appear in Contract / Screen / Route / NavHost ─
echo "[Rule 7] Contract / Screen / Route / NavHost → token types (forbidden)"

for token_pattern in "accessToken" "refreshToken" "AuthToken" "Authorization" "Bearer" "TokenStorage" "SecureTokenStorage" "DataStoreTokenStorage"; do
    check_rule \
        "feature src/main contains ${token_pattern}" \
        "${token_pattern}" \
        "feature/*/src/main/" \
        ""
done

# Manual check: only NavHost files in app, not DI modules
app_token_result=$(grep -rn "AuthToken\|accessToken\|refreshToken\|TokenStorage\|SecureTokenStorage\|DataStoreTokenStorage" \
    --include="*NavHost*" app/src/main/ 2>/dev/null || true)
if [ -n "$app_token_result" ]; then
    FAILED=$((FAILED + 1))
    VIOLATIONS="${VIOLATIONS}\n=== FAIL: app NavHost contains token ===\n${app_token_result}\n"
    echo "  FAIL: app NavHost contains token"
else
    PASSED=$((PASSED + 1))
    echo "  PASS: app NavHost contains token"
fi

# ── Rule 8: android.util.Log only allowed in core:logging ────────────
echo "[Rule 8] android.util.Log (only allowed in core:logging/AndroidAppLogger.kt)"

log_result=$(grep -rn "android\.util\.Log" --include="*.kt" feature/ domain/ data/ core/ app/ 2>/dev/null | grep -v "core/logging/src/main/.*/AndroidAppLogger.kt" || true)
if [ -n "$log_result" ]; then
    FAILED=$((FAILED + 1))
    VIOLATIONS="${VIOLATIONS}\n=== FAIL: Rule 8 - android.util.Log outside core:logging ===\n${log_result}\n"
    echo "  FAIL: android.util.Log outside core:logging"
else
    PASSED=$((PASSED + 1))
    echo "  PASS: android.util.Log restricted"
fi

# ── Rule 9: Sensitive content scan (source code only) ───────────────
echo "[Rule 9] Sensitive content scan (source code only)"

# Scan for hardcoded secrets in .kt / .kts files, excluding docs/ and README
sensitive_result=$(grep -rn \
    -E '(api[_-]?key|api[_-]?secret|client[_-]?secret|private[_-]?key|secret[_-]?key)\s*[:=]\s*"[A-Za-z0-9_\-]{8,}"' \
    --include="*.kt" --include="*.kts" \
    . 2>/dev/null | grep -v "/build/" | grep -v "/\.gradle/" | grep -v "/\.idea/" || true)

if [ -n "$sensitive_result" ]; then
    FAILED=$((FAILED + 1))
    VIOLATIONS="${VIOLATIONS}\n=== FAIL: Rule 9 - hardcoded secrets/key material ===\n${sensitive_result}\n"
    echo "  FAIL: hardcoded secrets/key material"
else
    PASSED=$((PASSED + 1))
    echo "  PASS: no hardcoded secrets detected"
fi

# ── Summary ─────────────────────────────────────────────────────────
echo ""
echo "=== Result: ${PASSED} passed, ${FAILED} failed ==="

if [ "$FAILED" -gt 0 ]; then
    echo ""
    echo "Violations:"
    echo -e "$VIOLATIONS"
    exit 1
fi

echo "Architecture boundary checks passed."
