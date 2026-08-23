#!/bin/bash

set -e

docker compose stop backend postgres

docker compose rm -f postgres

docker volume rm ipproject_postgres_data || true

docker compose up -d postgres

docker compose up -d --build backend