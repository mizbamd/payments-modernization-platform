package io.reference.fintech.events;

import java.math.BigDecimal;
import java.time.Instant;

/** Kicks off the settlement saga. */
public record SettlementRequested(
        String eventId,
        String aggregateId,
        int schemaVersion,
        Instant occurredAt,
        String settlementId,
        String debitAccount,
        String creditAccount,
        BigDecimal amount,
        String currency,
        String correlationId
) implements DomainEvent {
}
