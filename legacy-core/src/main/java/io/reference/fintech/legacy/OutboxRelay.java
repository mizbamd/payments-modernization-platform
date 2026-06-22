package io.reference.fintech.legacy;

import io.reference.fintech.events.Topics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Polls the outbox and relays rows to Kafka, then marks them published. A real deployment would use
 * Debezium reading the DB log; this poll-based relay keeps the demo dependency-free while preserving
 * the same at-least-once delivery semantics (consumers must be idempotent).
 */
@Component
public class OutboxRelay {

    private static final Logger log = LoggerFactory.getLogger(OutboxRelay.class);

    private final OutboxRepository outbox;
    private final KafkaTemplate<String, String> kafkaTemplate;
    private final boolean kafkaEnabled;

    public OutboxRelay(OutboxRepository outbox,
                       @Autowired(required = false) KafkaTemplate<String, String> kafkaTemplate,
                       org.springframework.core.env.Environment env) {
        this.outbox = outbox;
        this.kafkaTemplate = kafkaTemplate;
        this.kafkaEnabled = Boolean.parseBoolean(env.getProperty("legacy.kafka.enabled", "false"));
    }

    @Scheduled(fixedDelayString = "${legacy.outbox.poll-ms:2000}")
    @Transactional
    public void relay() {
        List<OutboxEvent> pending = outbox.findByPublishedFalseOrderByIdAsc();
        for (OutboxEvent event : pending) {
            if (kafkaEnabled && kafkaTemplate != null) {
                kafkaTemplate.send(Topics.LEGACY_CDC, event.getAggregateId(), event.getPayload());
            } else {
                log.info("[no-broker] relay outbox#{} aggregate={}", event.getId(), event.getAggregateId());
            }
            event.markPublished();
        }
    }
}
