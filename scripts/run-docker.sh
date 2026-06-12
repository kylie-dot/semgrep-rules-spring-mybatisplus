#!/bin/bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"

echo "=== Semgrep Rules: Spring Boot + MyBatis-Plus Security (Docker) ==="
echo ""

# Run with Docker
docker run --rm -v "${PROJECT_DIR}:/src" semgrep/semgrep semgrep --config /src/rules /src/tests

if [ $# -gt 0 ]; then
    TARGET_DIR="$(realpath "$1")"
    echo ""
    echo "--- Running rules against target: $1 ---"
    docker run --rm -v "${PROJECT_DIR}:/src" -v "${TARGET_DIR}:/target" semgrep/semgrep semgrep --config /src/rules /target
fi
