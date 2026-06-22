package io.reference.fintech.ledger;

import io.reference.fintech.events.PaymentPosted;
import io.reference.fintech.ledger.command.InsufficientFundsException;
import io.reference.fintech.ledger.command.LedgerCommandService;
import io.reference.fintech.ledger.command.PostPaymentCommand;
import io.reference.fintech.ledger.projection.BalanceProjector;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest
class LedgerCommandServiceTest {

    @Autowired
    LedgerCommandService ledger;

    @Autowired
    BalanceProjector projector;

    private PostPaymentCommand payment(String debit, String credit, String amount) {
        return new PostPaymentCommand(UUID.randomUUID().toString(), debit, credit,
                new BigDecimal(amount), "USD", UUID.randomUUID().toString());
    }

    @Test
    void postingMovesFundsBetweenAccounts() {
        String funding = "funding-" + UUID.randomUUID();
        String merchant = "merchant-" + UUID.randomUUID();

        ledger.postPayment(payment(funding, merchant, "150.00"));

        assertThat(ledger.currentBalance(funding)).isEqualByComparingTo("-150.00");
        assertThat(ledger.currentBalance(merchant)).isEqualByComparingTo("150.00");
    }

    @Test
    void replayingTheSamePaymentIdIsIdempotent() {
        String funding = "funding-" + UUID.randomUUID();
        String merchant = "merchant-" + UUID.randomUUID();
        PostPaymentCommand cmd = payment(funding, merchant, "75.00");

        PaymentPosted first = ledger.postPayment(cmd);
        PaymentPosted second = ledger.postPayment(cmd);

        assertThat(first.eventId()).isEqualTo(second.eventId());
        assertThat(ledger.currentBalance(merchant)).isEqualByComparingTo("75.00");
    }

    @Test
    void overdraftBeyondLimitIsRejected() {
        String drained = "drained-" + UUID.randomUUID();
        String sink = "sink-" + UUID.randomUUID();

        assertThatThrownBy(() -> ledger.postPayment(payment(drained, sink, "2000000")))
                .isInstanceOf(InsufficientFundsException.class);
    }

    @Test
    void reversalCompensatesTheOriginalPosting() {
        String funding = "funding-" + UUID.randomUUID();
        String merchant = "merchant-" + UUID.randomUUID();
        PostPaymentCommand cmd = payment(funding, merchant, "40.00");

        ledger.postPayment(cmd);
        ledger.reversePayment(cmd.paymentId(), "test", cmd.correlationId());

        assertThat(ledger.currentBalance(merchant)).isEqualByComparingTo("0.00");
        assertThat(ledger.currentBalance(funding)).isEqualByComparingTo("0.00");
    }

    @Test
    void readModelCanBeRebuiltFromTheEventLog() {
        String funding = "funding-" + UUID.randomUUID();
        String merchant = "merchant-" + UUID.randomUUID();
        ledger.postPayment(payment(funding, merchant, "10.00"));

        BigDecimal before = ledger.currentBalance(merchant);
        int applied = projector.rebuild();

        assertThat(applied).isGreaterThan(0);
        assertThat(ledger.currentBalance(merchant)).isEqualByComparingTo(before);
    }
}
