#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

# Освобождаем порт 8080, если на нём остался старый экземпляр backend
OLD_PIDS="$(lsof -ti :8080 2>/dev/null || true)"
if [ -n "$OLD_PIDS" ]; then
  kill $OLD_PIDS 2>/dev/null || true
  sleep 1
fi

if [ "${1:-}" = "--local" ] || [ "${1:-}" = "local" ]; then
  ./gradlew bootJar
  exec java -jar build/libs/backend-0.0.1-SNAPSHOT.jar --spring.profiles.active=local
fi

if [ -f ".env" ]; then
  set -a
  # shellcheck disable=SC1091
  source ".env"
  set +a
fi

# Если PostgreSQL не настроен, автоматически запускаем со встроенной БД H2
if [ -z "${DB_URL:-}" ]; then
  echo "[Database] DB_URL is not set — using embedded H2 (profile \"local\")"
  ./gradlew bootJar
  exec java -jar build/libs/backend-0.0.1-SNAPSHOT.jar --spring.profiles.active=local
fi

: "${DB_USERNAME:?DB_USERNAME is not set. Add it to backend/.env or run with --local.}"
: "${DB_PASSWORD:?DB_PASSWORD is not set. Add it to backend/.env or run with --local.}"

./gradlew bootJar
exec java -jar build/libs/backend-0.0.1-SNAPSHOT.jar
