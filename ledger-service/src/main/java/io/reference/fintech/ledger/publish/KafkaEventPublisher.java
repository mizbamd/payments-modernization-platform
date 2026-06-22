package io.reference.fintech.ledger.publish;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.reference.fintech.events.DomainEvent;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "ledger.kafka.enabled", havingValue = "true")
public class KafkaEventPublisher implements EventPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper mapper;

    public KafkaEventPublisher(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper mapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.mapper = mapper;
    }

    @Override
    public void publish(String topic, DomainEvent event) {
        try {
            // Key by aggregateId so all events for an account land on one partition => ordered.
            kafkaTemplate.send(topic, event.aggregateId(), mapper.writeValueAsString(event));
        } catch (Exception e) {
            throw new IllegalStateException("Failed to publish event " + event.eventId(), e);
        }
    }
}
