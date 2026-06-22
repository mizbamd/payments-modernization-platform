package io.reference.fintech.settlement;

import io.reference.fintech.settlement.port.LedgerPort;
import io.reference.fintech.settlement.port.RailPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Pure unit test of the saga state machine using in-memory fakes -- no Spring context, no running
 * ledger. Proves the forward path completes and, critically, that a rail failure triggers the
 * compensating ledger reversal and lands in FAILED.
 */
class SettlementSagaTest {

    private SagaInstanceRepository repo;
    private final List<String> reversed = new ArrayList<>();

    private final LedgerPort ledger = new LedgerPort() {
        @Override
        public void postPayment(String paymentId, String d, String c, BigDecimal a) {
            // succeeds
        }

        @Override
        public void reversePayment(String paymentId) {
            reversed.add(paymentId);
        }
    };

    private final RailPort rail = new MockLikeRail();

    static class MockLikeRail implements RailPort {
        @Override
        public void notifyRail(String settlementId, BigDecimal amount) {
            if (settlementId.startsWith("fail-")) {
                throw new RailException("rejected");
            }
        }
    }

    @BeforeEach
    @SuppressWarnings("unchecked")
    void setup() {
        repo = mock(SagaInstanceRepository.class);
        Map<String, SagaInstance> store = new HashMap<>();
        when(repo.findById(any())).thenAnswer(inv -> Optional.ofNullable(store.get(inv.getArgument(0))));
        when(repo.save(any())).thenAnswer(inv -> {
            SagaInstance s = inv.getArgument(0);
            store.put(s.getSettlementId(), s);
            return s;
        });
    }

    @Test
    void happyPathCompletes() {
        SettlementSaga saga = new SettlementSaga(repo, ledger, rail);

        SagaInstance result = saga.run("set-1", "a", "b", new BigDecimal("100"));

        assertThat(result.getState()).isEqualTo(SagaState.COMPLETED);
        assertThat(reversed).isEmpty();
    }

    @Test
    void railFailureTriggersCompensationAndFails() {
        SettlementSaga saga = new SettlementSaga(repo, ledger, rail);

        SagaInstance result = saga.run("fail-1", "a", "b", new BigDecimal("100"));

        assertThat(result.getState()).isEqualTo(SagaState.FAILED);
        assertThat(result.getFailureReason()).contains("NOTIFY_RAIL");
        assertThat(reversed).containsExactly(result.getPaymentId());
    }

    @Test
    void terminalSagaIsIdempotent() {
        SettlementSaga saga = new SettlementSaga(repo, ledger, rail);
        saga.run("set-2", "a", "b", new BigDecimal("50"));

        SagaInstance again = saga.run("set-2", "a", "b", new BigDecimal("50"));

        assertThat(again.getState()).isEqualTo(SagaState.COMPLETED);
    }
}
