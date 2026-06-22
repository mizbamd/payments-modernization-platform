#!/usr/bin/env bash
# End-to-end demo against a running stack (docker compose up --build).
# Shows CQRS posting + read model, a successful settlement saga, and a compensating reversal.
set -euo pipefail

LEDGER="${LEDGER:-http://localhost:8081}"
SETTLE="${SETTLE:-http://localhost:8082}"

say() { printf "\n\033[1;36m== %s ==\033[0m\n" "$1"; }

say "1. Post a payment (CQRS command) funding -> merchant"
curl -s -X POST "$LEDGER/api/payments" -H 'Content-Type: application/json' -d '{
  "paymentId": "pay-demo-1",
  "debitAccount": "funding-1",
  "creditAccount": "merchant-1",
  "amount": 250.00,
  "currency": "USD",
  "correlationId": "demo"
}' | jq .

say "2. Read merchant balance (CQRS query / projection)"
curl -s "$LEDGER/api/accounts/merchant-1/balance" | jq .

say "3. Replay same paymentId (idempotency -> no double post)"
curl -s -X POST "$LEDGER/api/payments" -H 'Content-Type: application/json' -d '{
  "paymentId": "pay-demo-1", "debitAccount": "funding-1", "creditAccount": "merchant-1",
  "amount": 250.00, "currency": "USD", "correlationId": "demo"
}' | jq .
curl -s "$LEDGER/api/accounts/merchant-1/balance" | jq .

say "4. Successful settlement SAGA"
curl -s -X POST "$SETTLE/api/settlements" -H 'Content-Type: application/json' -d '{
  "settlementId": "set-ok-1", "debitAccount": "funding-1", "creditAccount": "merchant-2", "amount": 99.00
}' | jq .

say "5. FAILING settlement SAGA (id starts with fail- => rail rejects => ledger reversal)"
curl -s -X POST "$SETTLE/api/settlements" -H 'Content-Type: application/json' -d '{
  "settlementId": "fail-1", "debitAccount": "funding-1", "creditAccount": "merchant-3", "amount": 10.00
}' | jq .

say "Done."
