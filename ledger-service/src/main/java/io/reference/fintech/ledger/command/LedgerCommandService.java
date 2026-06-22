package io.reference.fintech.ledger.command;

import io.reference.fintech.events.PaymentPosted;
import io.reference.fintech.events.PaymentReversed;
import io.reference.fintech.events.Topics;
import io.reference.fintech.ledger.projection.AccountBalance;
import io.reference.fintech.ledger.projection.AccountBalanceRepository;
import io.reference.fintech.ledger.projection.BalanceProjector;
import io.reference.fintech.ledger.publish.EventPublisher;
import io.reference.fintech.ledger.store.EventStore;
import io.reference.fintech.ledger.store.StoredEvent;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * The "C" in CQRS. Validates invariants, appends an immutable event, updates the read model, and
 * publishes the event. Idempotency on {@code paymentId} means the settlement saga can safely retry
 * without double-posting -- a non-negotiable property for payments, claims, and trades.
 */
@Service
public class LedgerCommandService {

    private final EventStore eventStore;
    private final BalanceProjector projector;
    private final AccountBalanceRepository balances;
    private final EventPublisher publisher;
    private final BigDecimal overdraftLimit;

    public LedgerCommandService(EventStore eventStore,
                                BalanceProjector projector,
                                AccountBalanceRepository balances,
                                EventPublisher publisher) {
        this.eventStore = eventStore;
        this.projector = projector;
        this.balances = balances;
        this.publisher = publisher;
        // Funding accounts are seeded with a large overdraft so demos do not require pre-funding.
        this.overdraftLimit = new BigDecimal("1000000");
    }

    @Transactional
    public PaymentPosted postPayment(PostPaymentCommand cmd) {
        var existing = eventStore.findByIdempotencyKey(cmd.paymentId());
        if (existing.isPresent()) {
            return (PaymentPosted) eventStore.deserialize(existing.get());
        }

        BigDecimal projectedDebit = currentBalance(cmd.debitAccount()).subtract(cmd.amount());
        if (projectedDebit.compareTo(overdraftLimit.negate()) < 0) {
            throw new InsufficientFundsException(cmd.debitAccount());
        }

        PaymentPosted event = new PaymentPosted(
                UUID.randomUUID().toString(),
                cmd.debitAccount(),
                1,
                Instant.now(),
                cmd.paymentId(),
                cmd.debitAccount(),
                cmd.creditAccount(),
                cmd.amount(),
                cmd.currency(),
                cmd.correlationId());

        eventStore.append(event, cmd.paymentId());
        projector.apply(event);
        publisher.publish(Topics.LEDGER_EVENTS, event);
        return event;
    }

    @Transactional
    public PaymentReversed reversePayment(String paymentId, String reason, String correlationId) {
        StoredEvent original = eventStore.findByIdempotencyKey(paymentId)
                .orElseThrow(() -> new IllegalArgumentException("Unknown paymentId " + paymentId));
        PaymentPosted posted = (PaymentPosted) eventStore.deserialize(original);

        PaymentReversed event = new PaymentReversed(
                UUID.randomUUID().toString(),
                posted.aggregateId(),
                1,
                Instant.now(),
                paymentId,
                reason,
                correlationId);

        eventStore.append(event, "reversal:" + paymentId);
        projector.apply(event);
        publisher.publish(Topics.LEDGER_EVENTS, event);
        return event;
    }

    @Transactional(readOnly = true)
    public BigDecimal currentBalance(String accountId) {
        return balances.findById(accountId)
                .map(AccountBalance::getBalance)
                .orElse(BigDecimal.ZERO);
    }
}
