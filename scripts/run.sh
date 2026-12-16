#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
if command -v mvn >/dev/null 2>&1; then mvn -q -DskipTests package
else ./mvnw -q -DskipTests package
fi
exec java -jar target/access-control-cli-1.0.0.jar "$@"
