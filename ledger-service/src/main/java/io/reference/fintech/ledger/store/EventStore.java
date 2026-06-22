package io.reference.fintech.ledger.store;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.reference.fintech.events.DomainEvent;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Thin facade over the append-only store. Assigns a per-aggregate {@code sequenceNo} so that the
 * unique constraint {@code (aggregate_id, sequence_no)} gives us optimistic concurrency for free:
 * two concurrent writers racing on the same account will collide on the constraint and one retries.
 */
@Component
public class EventStore {

    private final StoredEventRepository repository;
    private final ObjectMapper mapper;

    public EventStore(StoredEventRepository repository, ObjectMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Transactional
    public StoredEvent append(DomainEvent event, String idempotencyKey) {
        long nextSequence = repository.countByAggregateId(event.aggregateId());
        try {
            StoredEvent row = new StoredEvent(
                    event.eventId(),
                    event.aggregateId(),
                    nextSequence,
                    event.getClass().getSimpleName(),
                    idempotencyKey,
                    mapper.writeValueAsString(event),
                    event.occurredAt());
            return repository.save(row);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize event " + event.eventId(), e);
        }
    }

    @Transactional(readOnly = true)
    public Optional<StoredEvent> findByIdempotencyKey(String key) {
        return repository.findByIdempotencyKey(key);
    }

    @Transactional(readOnly = true)
    public List<StoredEvent> loadStream(String aggregateId) {
        return repository.findByAggregateIdOrderBySequenceNoAsc(aggregateId);
    }

    public DomainEvent deserialize(StoredEvent stored) {
        try {
            return mapper.readValue(stored.getPayload(), DomainEvent.class);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to deserialize event " + stored.getEventId(), e);
        }
    }
}
