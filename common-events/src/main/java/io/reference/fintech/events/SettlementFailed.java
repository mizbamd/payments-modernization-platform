package io.reference.fintech.events;

import java.time.Instant;

/** Terminal failure event for the settlement saga, emitted after compensations complete. */
public record SettlementFailed(
        String eventId,
        String aggregateId,
        int schemaVersion,
        Instant occurredAt,
        String settlementId,
        String failedStep,
        String reason,
        String correlationId
) implements DomainEvent {
}
