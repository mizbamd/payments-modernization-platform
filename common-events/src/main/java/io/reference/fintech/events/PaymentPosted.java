package io.reference.fintech.events;

import java.math.BigDecimal;
import java.time.Instant;

/** A debit/credit pair was durably appended to the event-sourced ledger. */
public record PaymentPosted(
        String eventId,
        String aggregateId,
        int schemaVersion,
        Instant occurredAt,
        String paymentId,
        String debitAccount,
        String creditAccount,
        BigDecimal amount,
        String currency,
        String correlationId
) implements DomainEvent {

    public PaymentPosted {
        if (amount == null || amount.signum() <= 0) {
            throw new IllegalArgumentException("amount must be positive");
        }
    }
}
