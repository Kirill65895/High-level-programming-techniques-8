#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
if command -v mvn >/dev/null 2>&1; then MVN=mvn; else MVN=./mvnw; fi
"$MVN" -q -DskipTests package
mkdir -p data logs
set +e
java -jar target/access-control-cli-1.0.0.jar --help >/dev/null
status=$?
set -e
if [[ "$status" -ne 1 ]]; then
  echo "Ошибка инициализации БД (код приложения: $status)" >&2
  exit "$status"
fi
echo "База данных инициализирована миграциями Flyway: data/accessdb"
