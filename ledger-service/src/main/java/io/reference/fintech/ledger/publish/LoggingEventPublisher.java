package io.reference.fintech.ledger.publish;

import io.reference.fintech.events.DomainEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

/** Default publisher used when no broker is configured (local dev / tests). */
@Component
@ConditionalOnProperty(name = "ledger.kafka.enabled", havingValue = "false", matchIfMissing = true)
public class LoggingEventPublisher implements EventPublisher {

    private static final Logger log = LoggerFactory.getLogger(LoggingEventPublisher.class);

    @Override
    public void publish(String topic, DomainEvent event) {
        log.info("[no-broker] would publish {} to {} (aggregate={})",
                event.getClass().getSimpleName(), topic, event.aggregateId());
    }
}
