#!/usr/bin/env bash
# auth -> customer -> mechanic -> service request -> status -> invoice
# Needs the backend running with the same ADMIN_EMAIL / ADMIN_PASSWORD exported.
set -euo pipefail
API=${API:-http://localhost:8080}
: "${ADMIN_EMAIL:?set ADMIN_EMAIL}" "${ADMIN_PASSWORD:?set ADMIN_PASSWORD}"
J='Content-Type: application/json'
# field of the last item in a JSON array: last <field>
last() { python3 -c "import sys,json; print(json.load(sys.stdin)[-1]['$1'])"; }
code() { curl -s -o /dev/null -w '%{http_code}' "$@"; }
expect() { local want=$1 label=$2; shift 2; local got; got=$(code "$@")
  [[ $got == "$want" ]] && echo "PASS $label ($got)" || { echo "FAIL $label: wanted $want, got $got"; exit 1; }; }

expect 401 "no token is rejected" "$API/customer"
curl -si -X OPTIONS "$API/customer" -H 'Origin: http://localhost:5173' -H 'Access-Control-Request-Method: GET' | grep -qi 'access-control-allow-origin: http://localhost:5173' && echo "PASS CORS preflight" || { echo "FAIL CORS preflight"; exit 1; }
TOKEN=$(curl -sf "$API/auth/login" -H "$J" -d "{\"email\":\"$ADMIN_EMAIL\",\"password\":\"$ADMIN_PASSWORD\"}")
A="Authorization: Bearer $TOKEN"
expect 200 "who am I" "$API/auth/me" -H "$A"
expect 401 "wrong password" "$API/auth/login" -H "$J" -d "{\"email\":\"$ADMIN_EMAIL\",\"password\":\"wrong-password\"}"

expect 200 "add customer" "$API/customer" -H "$A" -H "$J" -d '{"customerName":"Smoke Test","phoneNumber":"9876543210"}'
CID=$(curl -sf "$API/customer" -H "$A" | last customerId)
expect 200 "add mechanic" "$API/mechanic" -H "$A" -H "$J" -d '{"mechanicName":"Ravi","specialization":"Engine","experience":5}'
MID=$(curl -sf "$API/mechanic" -H "$A" | last mechanicId)
expect 200 "add service request" "$API/service" -H "$A" -H "$J" -d "{\"ownerName\":\"Smoke Test\",\"vehicleNumber\":\"GJ01AB1234\",\"serviceType\":\"Oil change\",\"estimatedCost\":1500,\"customer\":{\"customerId\":$CID}}"
SID=$(curl -sf "$API/service" -H "$A" | python3 -c "import sys,json; print(max(r['requestId'] for r in json.load(sys.stdin)))")
expect 409 "invoice before completion" "$API/service/$SID/invoice" -H "$A" -H "$J" -d '{}'
expect 200 "assign mechanic" -X PUT "$API/service/$SID/mechanics" -H "$A" -H "$J" -d "[$MID]"
for s in IN_PROGRESS COMPLETED; do
  expect 200 "status $s" -X PUT "$API/service/$SID/status" -H "$A" -H "$J" -d "{\"status\":\"$s\"}"
done
expect 200 "generate invoice" "$API/service/$SID/invoice" -H "$A" -H "$J" -d '{"paymentStatus":"PAID"}'
expect 409 "duplicate invoice" "$API/service/$SID/invoice" -H "$A" -H "$J" -d '{}'

U="user$RANDOM$RANDOM@example.com"
expect 200 "register front desk user" "$API/auth/register" -H "$J" -d "{\"username\":\"Desk\",\"email\":\"$U\",\"password\":\"password123\"}"
UT=$(curl -sf "$API/auth/login" -H "$J" -d "{\"email\":\"$U\",\"password\":\"password123\"}")
expect 403 "user cannot add mechanic" "$API/mechanic" -H "Authorization: Bearer $UT" -H "$J" -d '{"mechanicName":"X","specialization":"Y","experience":1}'
echo "All checks passed. Created customer $CID, mechanic $MID, job $SID."
