package io.reference.fintech.ledger.store;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import java.time.Instant;

/**
 * The write model: an append-only row in the event store. Nothing is ever updated or deleted.
 * State is always derived by replaying events, which is what makes the ledger auditable and
 * point-in-time reconstructable -- a hard requirement in regulated fintech and claims domains.
 */
@Entity
@Table(
        name = "stored_event",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_aggregate_sequence", columnNames = {"aggregate_id", "sequence_no"}),
                @UniqueConstraint(name = "uk_idempotency_key", columnNames = {"idempotency_key"})
        },
        indexes = @Index(name = "idx_global_offset", columnList = "global_offset")
)
public class StoredEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "global_offset")
    private Long globalOffset;

    @Column(name = "event_id", nullable = false, length = 64)
    private String eventId;

    @Column(name = "aggregate_id", nullable = false, length = 64)
    private String aggregateId;

    @Column(name = "sequence_no", nullable = false)
    private long sequenceNo;

    @Column(name = "event_type", nullable = false, length = 64)
    private String eventType;

    /** Idempotency key (e.g. paymentId). Null for events without one. */
    @Column(name = "idempotency_key", length = 64)
    private String idempotencyKey;

    @Lob
    @Column(name = "payload", nullable = false)
    private String payload;

    @Column(name = "occurred_at", nullable = false)
    private Instant occurredAt;

    protected StoredEvent() {
    }

    public StoredEvent(String eventId, String aggregateId, long sequenceNo, String eventType,
                       String idempotencyKey, String payload, Instant occurredAt) {
        this.eventId = eventId;
        this.aggregateId = aggregateId;
        this.sequenceNo = sequenceNo;
        this.eventType = eventType;
        this.idempotencyKey = idempotencyKey;
        this.payload = payload;
        this.occurredAt = occurredAt;
    }

    public Long getGlobalOffset() {
        return globalOffset;
    }

    public String getEventId() {
        return eventId;
    }

    public String getAggregateId() {
        return aggregateId;
    }

    public long getSequenceNo() {
        return sequenceNo;
    }

    public String getEventType() {
        return eventType;
    }

    public String getIdempotencyKey() {
        return idempotencyKey;
    }

    public String getPayload() {
        return payload;
    }

    public Instant getOccurredAt() {
        return occurredAt;
    }
}
