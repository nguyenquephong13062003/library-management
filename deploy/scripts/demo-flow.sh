#!/usr/bin/env bash
# Runs the whole story through the gateway: add a book, borrow, renew, return late, get fined.
# Needs jq. It adds demo data, so do not run it against a system with real readers.
set -euo pipefail
# shellcheck source=lib.sh
source "$(dirname "$0")/lib.sh"

run_id=$(date +%s)
correlation_id="demo-$run_id"
admin=$(token_for admin1)
librarian=$(token_for librarian1)
reader=$(token_for reader1)
reader_user_id=00000000-0000-4000-8000-000000000003

# call <token> <method> <path> [json] [extra curl options]: prints the body, stops on an error status
call() {
  local token=$1 method=$2 path=$3 body=${4:-} response status
  shift $(($# < 4 ? $# : 4))
  response=$(curl -sS --max-time 30 -w '\n%{http_code}' -X "$method" "$GATEWAY_URL/api/v1$path" \
    -H "Authorization: Bearer $token" -H "X-Correlation-Id: $correlation_id" \
    -H 'Content-Type: application/json' ${body:+--data "$body"} "$@")
  status=${response##*$'\n'}
  response=${response%$'\n'*}
  if ((status >= 400)); then
    echo "$method $path -> $status: $response" >&2
    return 1
  fi
  printf '%s' "$response"
}

step() { printf '\n== %s\n' "$1"; }

# Messages between services take a moment, so ask again for up to 30 seconds.
wait_for() {
  local filter=$1 result
  shift
  for _ in $(seq 30); do
    result=$(call "$@")
    if jq -e "$filter" <<< "$result" > /dev/null; then
      jq "$filter" <<< "$result"
      return
    fi
    sleep 1
  done
  echo "Gave up waiting for: $filter" >&2
  return 1
}

step "Librarian adds a book with one copy"
author=$(call "$librarian" POST /authors '{"fullName":"Tô Hoài"}' | jq -r .data.id)
category=$(call "$librarian" POST /categories \
  "{\"code\":\"DEMO_$run_id\",\"name\":\"Thiếu nhi $run_id\",\"sortOrder\":1}" | jq -r .data.id)
book=$(call "$librarian" POST /books \
  "{\"title\":\"Dế Mèn phiêu lưu ký\",\"authorIds\":[\"$author\"],\"categoryIds\":[\"$category\"]}" |
  jq -r .data.id)
call "$librarian" POST /book-copies "{\"bookId\":\"$book\",\"barcode\":\"DEMO-$run_id\"}" |
  jq -c '.data | {id, barcode, status}'

step "Reader 1 has a library card"
member=$(call "$librarian" GET "/members?q=DEMO-READER1" | jq -r '.data[0].id // empty')
if [[ -z $member ]]; then
  member=$(call "$librarian" POST /members "{\"userId\":\"$reader_user_id\",
    \"cardNumber\":\"DEMO-READER1\",\"fullName\":\"Độc giả Chi\",\"email\":\"reader1@library.example\",
    \"cardExpiresOn\":\"$(date -d '+1 year' +%F)\"}" | jq -r .data.id)
fi
echo "member $member"

step "Borrow, then renew once"
loan=$(call "$librarian" POST /loans "{\"memberId\":\"$member\",\"bookId\":\"$book\"}" \
  -H "Idempotency-Key: $(cat /proc/sys/kernel/random/uuid)" | jq -r .data.id)
call "$librarian" GET "/loans/$loan" | jq -c '.data | {status, dueOn}'
call "$reader" POST "/loans/$loan/renew" | jq -c '.data | {status, dueOn, renewalCount}'

step "The only copy is out, so a second loan is refused"
call "$librarian" POST /loans "{\"memberId\":\"$member\",\"bookId\":\"$book\"}" \
  -H "Idempotency-Key: $(cat /proc/sys/kernel/random/uuid)" || true

step "Pretend 24 days have passed: the loan is now 3 days late"
docker compose exec -T circulation-db psql -qU circulation -d circulation -v ON_ERROR_STOP=1 \
  -c "update loans set borrowed_at = borrowed_at - interval '24 days',
      due_on = (now() at time zone 'Asia/Ho_Chi_Minh')::date - 3 where id = '$loan'"

step "Return: the copy is free again and the fine is recorded"
call "$librarian" POST "/loans/$loan/return" | jq -c '.data | {status, dueOn, returnedAt}'
wait_for '.data[0] | select(.) | {daysLate, dailyRate, amount}' "$reader" GET "/fines?loanId=$loan"
wait_for '.data[0] | select(.status == "AVAILABLE") | {barcode, status}' \
  "$librarian" GET "/book-copies?bookId=$book"

step "Only an administrator may change the daily rate"
call "$librarian" POST /fine-policies \
  "{\"dailyRate\":6000,\"validFrom\":\"$(date -d '+30 days' +%F)\"}" || true
call "$admin" GET /fine-policies | jq -c '.data[0] | {dailyRate, validFrom, validTo}'

printf '\nDone. Search in Kibana for correlationId: "%s"\n' "$correlation_id"
