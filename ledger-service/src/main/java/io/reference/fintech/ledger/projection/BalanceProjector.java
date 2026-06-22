package io.reference.fintech.ledger.projection;

import io.reference.fintech.events.DomainEvent;
import io.reference.fintech.events.PaymentPosted;
import io.reference.fintech.events.PaymentReversed;
import io.reference.fintech.ledger.store.EventStore;
import io.reference.fintech.ledger.store.StoredEvent;
import io.reference.fintech.ledger.store.StoredEventRepository;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Applies events to the balance read model. In this reference impl the projector runs in the same
 * transaction as the append for read-your-writes consistency (see ADR-0003). In production the same
 * apply() logic runs in a separate consumer off Kafka, tracking {@code lastOffset} for idempotent
 * replay -- which is how the read model is rebuilt after a schema change or corruption.
 */
@Component
public class BalanceProjector {

    private final AccountBalanceRepository balances;
    private final StoredEventRepository events;
    private final EventStore eventStore;

    public BalanceProjector(AccountBalanceRepository balances,
                            StoredEventRepository events,
                            EventStore eventStore) {
        this.balances = balances;
        this.events = events;
        this.eventStore = eventStore;
    }

    @Transactional
    public void apply(DomainEvent event) {
        switch (event) {
            case PaymentPosted p -> {
                adjust(p.debitAccount(), p.amount().negate());
                adjust(p.creditAccount(), p.amount());
            }
            case PaymentReversed r -> reverse(r.paymentId());
            default -> {
                // Other event types do not affect balances.
            }
        }
    }

    /** Rebuilds the entire read model from the event log -- the CQRS replay/recovery path. */
    @Transactional
    public int rebuild() {
        balances.deleteAllInBatch();
        int applied = 0;
        for (StoredEvent stored : events.findByGlobalOffsetGreaterThanOrderByGlobalOffsetAsc(-1)) {
            apply(eventStore.deserialize(stored));
            applied++;
        }
        return applied;
    }

    private void reverse(String paymentId) {
        events.findByIdempotencyKey(paymentId)
                .map(eventStore::deserialize)
                .filter(PaymentPosted.class::isInstance)
                .map(PaymentPosted.class::cast)
                .ifPresent(original -> {
                    adjust(original.debitAccount(), original.amount());
                    adjust(original.creditAccount(), original.amount().negate());
                });
    }

    private void adjust(String accountId, BigDecimal delta) {
        AccountBalance account = balances.findById(accountId)
                .orElseGet(() -> new AccountBalance(accountId, BigDecimal.ZERO));
        account.setBalance(account.getBalance().add(delta));
        balances.save(account);
    }

    public Map<String, BigDecimal> snapshot() {
        return balances.findAll().stream()
                .collect(java.util.stream.Collectors.toMap(
                        AccountBalance::getAccountId, AccountBalance::getBalance));
    }
}
