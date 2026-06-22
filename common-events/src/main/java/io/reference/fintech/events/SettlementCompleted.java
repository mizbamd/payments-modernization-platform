package io.reference.fintech.events;

import java.time.Instant;

/** Terminal success event for the settlement saga. */
public record SettlementCompleted(
        String eventId,
        String aggregateId,
        int schemaVersion,
        Instant occurredAt,
        String settlementId,
        String paymentId,
        String correlationId
) implements DomainEvent {
}
