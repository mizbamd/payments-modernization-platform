# ADR-0003: CQRS with event sourcing for the ledger

- Status: Accepted
- Date: 2026-06-22

## Context
A financial ledger must be auditable, point-in-time reconstructable, and correct under concurrency.
Mutable balance rows lose history and make audit/regulatory reconstruction expensive.

## Decision
Use **event sourcing** for the write model: an append-only `stored_event` log is the source of
truth. Use **CQRS** to serve reads from a separate, denormalized `account_balance` projection that
is rebuildable by replaying events. Per-aggregate `sequence_no` with a unique constraint provides
optimistic concurrency; `idempotency_key` (paymentId) makes posting safe to retry.

## Decision detail: synchronous vs asynchronous projection
In this reference implementation the projection is updated in the **same transaction** as the append
for read-your-writes consistency and demo simplicity. In production the same `apply()` logic runs in
a **separate Kafka consumer** tracking `lastOffset`, accepting eventual consistency in exchange for
write/read scaling independence. Both paths share one projector implementation.

## Consequences
- Positive: full audit trail, time-travel, independent read scaling, trivial recovery (replay).
- Negative: more moving parts than CRUD; eventual consistency (async mode) requires UX handling;
  event schema evolution must be managed (versioned events in `common-events`).
