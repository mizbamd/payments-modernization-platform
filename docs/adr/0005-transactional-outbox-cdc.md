# ADR-0005: Transactional outbox for change-data-capture

- Status: Accepted
- Date: 2026-06-22

## Context
During coexistence, legacy state changes must reach the new platform reliably. A naive dual-write
(write DB, then publish to Kafka) can lose events if the process crashes between the two operations.

## Decision
Use the **transactional outbox** pattern. The legacy core writes the business change and an `OUTBOX`
row in the **same database transaction**. A relay process publishes unsent outbox rows to Kafka and
marks them published. In production this relay is Debezium reading the DB transaction log; here it is
a poll-based relay to keep the demo dependency-free. Delivery is at-least-once, so all consumers
(the ACL, the lakehouse) must be idempotent.

## Consequences
- Positive: no lost events, no distributed transaction, non-invasive to the legacy app.
- Negative: at-least-once delivery pushes idempotency onto consumers; outbox table needs pruning.
