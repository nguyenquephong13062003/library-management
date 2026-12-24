# Shared by the other scripts: settings from .env, tokens and API calls.
# shellcheck shell=bash

cd "$(dirname "${BASH_SOURCE[0]}")/../.." || exit

env_value() {
  sed -n "s/^$1=//p" .env | tail -n 1 | sed 's/^"\(.*\)"$/\1/'
}

GATEWAY_URL="${GATEWAY_URL:-http://localhost:8080}"
KEYCLOAK_URL="${KEYCLOAK_URL:-http://localhost:8180}"

# The password goes through stdin, so it never shows up in the process list.
token_for() {
  printf 'grant_type=password&client_id=library-postman&username=%s&password=%s' \
    "$1" "$(env_value DEMO_USER_PASSWORD)" |
    curl -fsS --max-time 15 --data @- \
      "$KEYCLOAK_URL/realms/library/protocol/openid-connect/token" |
    sed -n 's/.*"access_token":"\([^"]*\)".*/\1/p'
}
