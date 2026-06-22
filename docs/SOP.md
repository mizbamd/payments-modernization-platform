# Standard Operating Procedure (SOP): FinTech Modernization Platform

Operational runbook for deploying, operating, and recovering the platform. Audience: platform/SRE.

## 1. Services and ports
| Service | Port | Health |
|---|---|---|
| strangler-gateway | 8090 | `/actuator/health` |
| ledger-service | 8081 | `/actuator/health` |
| settlement-orchestrator | 8082 | `/actuator/health` |
| legacy-core | 8080 | `/actuator/health` |

## 2. Startup / deployment
1. Provision infra: Kafka (or Redpanda) and Postgres.
2. Deploy `ledger-service` and `legacy-core`; confirm `/actuator/health` is UP.
3. Deploy `settlement-orchestrator` and `strangler-gateway`.
4. Local/full stack: `docker compose up --build`. Validate with `./scripts/demo.sh`.

## 3. Routine operations
- **Health**: scrape `/actuator/prometheus` on each service. Alert on golden signals.
- **Strangler weight change**: adjust the `Weight=accounts, <n>` routes in the gateway config and
  redeploy the gateway. Increase the new-service weight only after reconciliation (section 5) passes.
- **Backlog watch**: monitor Kafka consumer lag on `ledger.events.v1` and `legacy.account.cdc.v1`.

## 4. Incident response
| Symptom | First action | Remediation |
|---|---|---|
| 5xx spike on ledger writes | Check DB and Kafka health | Scale ledger-service; if deploy-related, the canary auto-rolls back |
| Settlement failures rising | Inspect saga states in `saga_instance` | Identify failing step; rail outage => settlements compensate and retry later |
| Consumer lag growing | Check projector/consumer health | Scale consumers; backpressure upstream if needed |
| Read model wrong | Compare against event log | Run projection rebuild (section 6) |

## 5. Reconciliation (during coexistence)
1. Consume `legacy.account.cdc.v1` into a comparison table.
2. Compare legacy balances to the new `account_balance` projection per account.
3. Investigate any delta beyond tolerance before increasing the strangler weight.

## 6. Read-model rebuild (recovery)
`POST /api/admin/rebuild-projection` on ledger-service. This replays the event log into the balance
projection. Safe to run anytime; the event store is the source of truth.

## 7. Rollback
- **Application**: canary analysis auto-aborts and reverts on SLO breach (see `deploy/k8s/canary`).
  Manual: `kubectl argo rollouts abort ledger-service` then `undo`.
- **Migration**: set the gateway `accounts-modern` weight to 0 to route fully back to legacy.

## 8. Change management
All schema/event changes are backward-compatible and version-bumped in `common-events`. Record the
rationale as an ADR in `docs/adr/`.
