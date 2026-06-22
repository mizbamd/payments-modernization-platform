package io.reference.fintech.events;

import java.math.BigDecimal;
import java.time.Instant;

/**
 * Change-data-capture event emitted by the legacy core's transactional outbox.
 *
 * <p>The Anti-Corruption Layer in the new services consumes this and translates the legacy
 * row shape into the modern ledger domain model, so legacy schema quirks never leak inward.
 */
public record LegacyAccountChanged(
        String eventId,
        String aggregateId,
        int schemaVersion,
        Instant occurredAt,
        String legacyAccountNo,
        BigDecimal legacyBalance,
        String legacyStatusCode,
        long legacyRowVersion
) implements DomainEvent {
}
