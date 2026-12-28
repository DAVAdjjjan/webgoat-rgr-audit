#!/bin/sh
# Ізольоване розгортання: мережа --internal не має маршруту назовні, порти на хост не публікуються.
# Використання: audit/scripts/deploy.sh [образ] [ім'я контейнера]
set -eu
cd "$(dirname "$0")/../.."
IMG=${1:-webgoat-rgr:before}; NAME=${2:-webgoat}
docker network inspect rgr-isolated >/dev/null 2>&1 || docker network create --internal rgr-isolated >/dev/null
docker image inspect "$IMG" >/dev/null 2>&1 || docker build -q -f audit/Dockerfile -t "$IMG" .
docker rm -f "$NAME" >/dev/null 2>&1 || true
docker run -d --name "$NAME" --network rgr-isolated --network-alias "$NAME" "$IMG" >/dev/null
