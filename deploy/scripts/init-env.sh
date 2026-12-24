#!/usr/bin/env bash
# Creates .env from .env.example with a random value for every secret.
set -euo pipefail
cd "$(dirname "$0")/../.."

if [[ -e .env ]]; then
  echo ".env already exists; nothing changed." >&2
  exit 1
fi
umask 077
while IFS= read -r line; do
  if [[ $line == *=change-me ]]; then
    line="${line%change-me}$(od -An -N16 -tx1 /dev/urandom | tr -d ' \n')"
  fi
  printf '%s\n' "$line"
done < .env.example > .env
echo "Created .env"
