#!/usr/bin/env bash
# Read-only check after a deployment: login works and every service answers through the gateway.
set -euo pipefail
# shellcheck source=lib.sh
source "$(dirname "$0")/lib.sh"

failed=0

expect() {
  local wanted=$1 path=$2 status
  shift 2
  status=$(curl -s -o /dev/null -w '%{http_code}' --max-time 15 "$@" "$GATEWAY_URL$path") || true
  if [[ $status == "$wanted" ]]; then
    echo "ok    $path -> $status"
  else
    echo "FAIL  $path -> $status, expected $wanted"
    failed=1
  fi
}

token=$(token_for librarian1) || true
if [[ -z $token ]]; then
  echo "FAIL  login at $KEYCLOAK_URL"
  exit 1
fi
echo "ok    login"

expect 401 /api/v1/books
for path in books members book-copies loans fines notifications; do
  expect 200 "/api/v1/$path?size=1" -H "Authorization: Bearer $token"
done
exit "$failed"
