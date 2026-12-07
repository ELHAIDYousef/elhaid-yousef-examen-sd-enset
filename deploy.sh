#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"

GATEWAY=${GATEWAY_URL:-http://localhost:8888}
EUREKA=${EUREKA_URL:-http://localhost:8761}

echo "==> 1/4 Build (Maven)"
./mvnw -B -q -DskipTests clean package

echo "==> 2/4 Docker images"
docker compose build

echo "==> 3/4 Deploy"
docker compose up -d

echo "==> 4/4 HTTP tests"
echo -n "Waiting for the 5 services in Eureka"
for i in $(seq 1 90); do
  count=$(curl -s -H 'Accept: application/json' "$EUREKA/eureka/apps" | grep -o '"status":"UP"' | wc -l || true)
  if [ "${count:-0}" -ge 5 ]; then break; fi
  echo -n "."
  sleep 5
done
echo

fail=0
check() {
  local name=$1 url=$2 expected=${3:-200}
  code=$(curl -s -o /dev/null -w '%{http_code}' "$url" || true)
  if [ "$code" = "$expected" ]; then echo "OK   $name ($code)"; else echo "FAIL $name (got $code, expected $expected)"; fail=1; fi
}

check "Eureka apps" "$EUREKA/eureka/apps"
check "Config server" "http://localhost:9999/beneficiary-service/default"
check "Beneficiaries through gateway" "$GATEWAY/query/beneficiaries"
check "Transfers through gateway" "$GATEWAY/query/transfers"
check "Unknown beneficiary -> 404" "$GATEWAY/query/beneficiaries/unknown" 404
check "Frontend" "http://localhost:4200"

created=$(curl -s -w ' %{http_code}' -H 'Content-Type: application/json' \
  -d '{"lastName":"Deploy","firstName":"Test","rib":"012345678901234567890104","type":"PHYSICAL"}' \
  "$GATEWAY/commands/beneficiaries/create")
case "$created" in
  *" 200") echo "OK   Create beneficiary through gateway" ;;
  *) echo "FAIL Create beneficiary: $created"; fail=1 ;;
esac

if [ "$fail" -ne 0 ]; then echo "Deployment tests FAILED"; exit 1; fi
echo "Deployment tests passed"
