package io.reference.fintech.ledger.publish;

import io.reference.fintech.events.DomainEvent;

/** Abstraction so the command path does not depend on Kafka directly (testable, swappable). */
public interface EventPublisher {

    void publish(String topic, DomainEvent event);
}
