#!/usr/bin/env bash
set -euo pipefail

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$SCRIPT_DIR"

if [ "${1:-}" = "--local" ]; then
  ./gradlew bootJar
  exec java -jar build/libs/backend-0.0.1-SNAPSHOT.jar --spring.profiles.active=local
fi

if [ -f ".env" ]; then
  set -a
  # shellcheck disable=SC1091
  source ".env"
  set +a
fi

: "${DB_URL:?DB_URL is not set. Create backend/.env from .env.example, export DB_URL, or run with --local.}"
: "${DB_USERNAME:?DB_USERNAME is not set. Create backend/.env from .env.example or export DB_USERNAME.}"
: "${DB_PASSWORD:?DB_PASSWORD is not set. Create backend/.env from .env.example or export DB_PASSWORD.}"

./gradlew bootJar
exec java -jar build/libs/backend-0.0.1-SNAPSHOT.jar
