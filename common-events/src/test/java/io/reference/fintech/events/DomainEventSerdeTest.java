package io.reference.fintech.events;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class DomainEventSerdeTest {

    private final ObjectMapper mapper = JsonMapper.builder()
            .addModule(new JavaTimeModule())
            .build();

    @Test
    void roundTripsPolymorphicallyByEventType() throws Exception {
        DomainEvent event = new PaymentPosted(
                UUID.randomUUID().toString(), "acct-1", 1, Instant.now(),
                "pay-1", "acct-1", "acct-2", new BigDecimal("100.00"), "USD", "corr-1");

        String json = mapper.writeValueAsString(event);
        DomainEvent back = mapper.readValue(json, DomainEvent.class);

        assertInstanceOf(PaymentPosted.class, back);
        assertEquals(event.aggregateId(), back.aggregateId());
    }

    @Test
    void rejectsNonPositiveAmounts() {
        assertThrows(IllegalArgumentException.class, () -> new PaymentPosted(
                "e", "a", 1, Instant.now(), "p", "a", "b",
                new BigDecimal("-1"), "USD", "c"));
    }
}
