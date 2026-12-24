#!/usr/bin/env bash
set -euo pipefail
BASE_URL="${1:-http://127.0.0.1:8080}"
health="$(curl --fail --silent --show-error "$BASE_URL/health")"
summary="$(curl --fail --silent --show-error "$BASE_URL/api/summary?values=2,4,8,16")"
invalid_status="$(curl --silent --output /dev/null --write-out '%{http_code}' "$BASE_URL/api/summary?values=bad")"
[[ "$health" == '{"status":"ok"}' ]]
[[ "$summary" == '{"count":4,"sum":30.0,"min":2.0,"max":16.0,"average":7.5}' ]]
[[ "$invalid_status" == "400" ]]
printf 'E2E PASS\nhealth: %s\nsummary: %s\ninvalid input: HTTP %s\n' "$health" "$summary" "$invalid_status"
