package io.reference.fintech.events;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

import java.time.Instant;

/**
 * Marker for all events on the shared backbone.
 *
 * <p>Events are versioned by {@code schemaVersion} so producers can evolve payloads without
 * breaking downstream consumers (the lakehouse, read-model projectors, the strangler gateway).
 * This is the contract that lets the legacy core and the new services coexist during migration.
 */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, property = "eventType")
@JsonSubTypes({
        @JsonSubTypes.Type(value = PaymentPosted.class, name = "PaymentPosted"),
        @JsonSubTypes.Type(value = PaymentReversed.class, name = "PaymentReversed"),
        @JsonSubTypes.Type(value = SettlementRequested.class, name = "SettlementRequested"),
        @JsonSubTypes.Type(value = SettlementCompleted.class, name = "SettlementCompleted"),
        @JsonSubTypes.Type(value = SettlementFailed.class, name = "SettlementFailed"),
        @JsonSubTypes.Type(value = LegacyAccountChanged.class, name = "LegacyAccountChanged")
})
public sealed interface DomainEvent
        permits PaymentPosted, PaymentReversed, SettlementRequested,
        SettlementCompleted, SettlementFailed, LegacyAccountChanged {

    String eventId();

    /** Partition/ordering key. Same aggregate id => same partition => ordered. */
    String aggregateId();

    int schemaVersion();

    Instant occurredAt();
}
