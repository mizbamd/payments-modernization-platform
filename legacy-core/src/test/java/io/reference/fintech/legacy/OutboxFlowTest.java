package io.reference.fintech.legacy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class OutboxFlowTest {

    @Autowired
    LegacyAccountService service;

    @Autowired
    OutboxRepository outbox;

    @Test
    void businessChangeAndOutboxRowCommitInSameTransaction() {
        long before = outbox.count();

        service.upsert("ACCT-001", new BigDecimal("500.00"));
        service.debit("ACCT-001", new BigDecimal("125.00"));

        assertThat(outbox.count()).isEqualTo(before + 2);
        assertThat(outbox.findByPublishedFalseOrderByIdAsc()).isNotEmpty();
    }
}
