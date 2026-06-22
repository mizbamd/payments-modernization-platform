package io.reference.fintech.events;

import java.time.Instant;

/** Compensating event emitted when a settlement saga rolls back a previously posted payment. */
public record PaymentReversed(
        String eventId,
        String aggregateId,
        int schemaVersion,
        Instant occurredAt,
        String paymentId,
        String reason,
        String correlationId
) implements DomainEvent {
}
