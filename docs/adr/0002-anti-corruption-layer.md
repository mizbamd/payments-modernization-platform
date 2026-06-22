# ADR-0002: Anti-Corruption Layer between legacy and new domain models

- Status: Accepted
- Date: 2026-06-22

## Context
The legacy schema uses cryptic, denormalized shapes (`ACCT_NO`, `STAT_CD`, `ROW_VERS`). If these
leak into the new services, the new model inherits decades of accidental complexity and the two
systems become coupled, defeating the modernization.

## Decision
Introduce an **Anti-Corruption Layer (ACL)**. Legacy state reaches the new platform only as CDC
events (`LegacyAccountChanged`). A dedicated translator maps legacy fields into the clean ledger
domain (`Account`, `Money`, explicit lifecycle states). No new service reads the legacy database.

## Consequences
- Positive: the new domain model stays clean and independently evolvable; legacy quirks are
  quarantined to one translation component.
- Negative: an extra mapping layer to maintain while both systems coexist; mapping must be tested
  against real legacy edge cases.
