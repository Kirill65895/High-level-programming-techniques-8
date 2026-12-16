#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
JAR="target/access-control-cli-1.0.0.jar"
if [[ ! -f "$JAR" ]]; then
  echo "JAR не найден. Сначала выполните ./mvnw clean package"
  exit 1
fi
jar tf "$JAR" | grep -E 'BOOT-INF/classes/com/example/access/AccessControlApplicationKt.class$' || {
  echo "Главный Kotlin-класс отсутствует в JAR."
  exit 2
}
echo "Главный класс найден в JAR."
