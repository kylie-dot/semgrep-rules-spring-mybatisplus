#!/bin/bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "$0")" && pwd)"
PROJECT_DIR="$(dirname "$SCRIPT_DIR")"

echo "=== Semgrep Rules: Spring Boot + MyBatis-Plus Security ==="
echo ""

# Check if semgrep is installed
if ! command -v semgrep &> /dev/null; then
    echo "[ERROR] semgrep not found. Install with: pipx install semgrep"
    exit 1
fi

echo "Semgrep version: $(semgrep --version 2>&1 | head -1)"
echo ""

# Run rules against tests
echo "--- Running rules against test files ---"
semgrep --config "$PROJECT_DIR/rules/" "$PROJECT_DIR/tests/"

# If target directory provided, scan it too
if [ $# -gt 0 ]; then
    echo ""
    echo "--- Running rules against target: $1 ---"
    semgrep --config "$PROJECT_DIR/rules/" "$1"
fi
