package io.reference.fintech.ledger.store;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface StoredEventRepository extends JpaRepository<StoredEvent, Long> {

    List<StoredEvent> findByAggregateIdOrderBySequenceNoAsc(String aggregateId);

    Optional<StoredEvent> findByIdempotencyKey(String idempotencyKey);

    long countByAggregateId(String aggregateId);

    List<StoredEvent> findByGlobalOffsetGreaterThanOrderByGlobalOffsetAsc(long globalOffset);
}
