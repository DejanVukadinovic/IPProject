#!/bin/bash

set -euo pipefail

if ! grep -q '^SPRING_PROFILES_ACTIVE=' .env 2>/dev/null; then
  printf '\nSPRING_PROFILES_ACTIVE=docker,dev\n' >> .env
fi

docker compose up -d --build
docker compose ps

for attempt in {1..30}; do
  if curl --fail --silent http://localhost:8080/api/health; then
    echo
    exit 0
  fi
  sleep 2
done

echo "Backend did not become healthy within 60 seconds." >&2
exit 1
