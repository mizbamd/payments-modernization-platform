package io.reference.fintech.legacy;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

import java.time.Instant;

/**
 * Transactional outbox row. Written in the same DB transaction as the business change, then relayed
 * to Kafka asynchronously. This is the reliable, non-invasive CDC mechanism that avoids dual-write
 * inconsistencies and does not require a shared database with the new platform.
 */
@Entity
@Table(name = "OUTBOX")
public class OutboxEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "aggregate_id", nullable = false)
    private String aggregateId;

    @Lob
    @Column(name = "payload", nullable = false)
    private String payload;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "published", nullable = false)
    private boolean published = false;

    protected OutboxEvent() {
    }

    public OutboxEvent(String aggregateId, String payload) {
        this.aggregateId = aggregateId;
        this.payload = payload;
    }

    public Long getId() {
        return id;
    }

    public String getAggregateId() {
        return aggregateId;
    }

    public String getPayload() {
        return payload;
    }

    public boolean isPublished() {
        return published;
    }

    public void markPublished() {
        this.published = true;
    }
}
