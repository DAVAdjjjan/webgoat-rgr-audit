#!/bin/sh
# SAST (Semgrep), SCA (Grype), секрети (Gitleaks). Використання: audit/scripts/scan.sh before|after
set -eu
cd "$(dirname "$0")/../.."
OUT=audit/scans/$1; mkdir -p "$OUT"
docker run --rm -v "$PWD":/src -w /src semgrep/semgrep:latest semgrep scan --metrics=off \
  --config p/java --config p/findsecbugs --config p/owasp-top-ten --config p/secrets \
  --exclude src/test --exclude audit --exclude target \
  --json-output="$OUT/semgrep.json" src/main > "$OUT/semgrep.txt" 2>&1 || true
docker run --rm -v "$PWD":/src -v rgr-grype:/.cache -e GRYPE_DB_CACHE_DIR=/.cache anchore/grype:latest \
  file:/src/target/webgoat-2026.5.jar -o json --file "/src/$OUT/grype.json" -q || true
docker run --rm -v "$PWD":/src ghcr.io/gitleaks/gitleaks:latest dir /src/src \
  --report-format json --report-path "/src/$OUT/gitleaks.json" --exit-code 0 --no-banner
{ echo "date: $(date -u +%FT%TZ)"; echo "commit: $(git rev-parse HEAD)"
  docker run --rm semgrep/semgrep:latest semgrep --version
  docker run --rm anchore/grype:latest version | grep '^Version'
  docker run --rm ghcr.io/gitleaks/gitleaks:latest version; } > "$OUT/versions.txt" 2>&1
