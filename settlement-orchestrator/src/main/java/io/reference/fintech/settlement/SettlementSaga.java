package io.reference.fintech.settlement;

import io.reference.fintech.settlement.port.LedgerPort;
import io.reference.fintech.settlement.port.RailPort;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Orchestration-based SAGA. A single coordinator drives each step and, on failure, runs the
 * compensating actions for the steps that already succeeded -- in reverse order. This is preferred
 * over choreography when the workflow is complex and you need a single place to reason about state,
 * timeouts, and compensation (claims adjudication, trade settlement, payment processing).
 *
 * <p>Forward path: reserve funds -> post to ledger -> notify rail -> complete.
 * <p>Compensation: if the rail rejects after the ledger posted, reverse the ledger posting.
 */
@Service
public class SettlementSaga {

    private static final Logger log = LoggerFactory.getLogger(SettlementSaga.class);

    private final SagaInstanceRepository repository;
    private final LedgerPort ledger;
    private final RailPort rail;

    public SettlementSaga(SagaInstanceRepository repository, LedgerPort ledger, RailPort rail) {
        this.repository = repository;
        this.ledger = ledger;
        this.rail = rail;
    }

    @Transactional
    public SagaInstance run(String settlementId, String debitAccount, String creditAccount, BigDecimal amount) {
        SagaInstance saga = repository.findById(settlementId)
                .orElseGet(() -> new SagaInstance(settlementId, debitAccount, creditAccount, amount));

        if (saga.getState() == SagaState.COMPLETED || saga.getState() == SagaState.FAILED) {
            return saga; // idempotent: already terminal
        }

        String paymentId = saga.getPaymentId() != null
                ? saga.getPaymentId()
                : "pay-" + UUID.randomUUID();
        saga.setPaymentId(paymentId);

        try {
            reserveFunds(saga);
            postToLedger(saga, paymentId);
            notifyRail(saga);
            complete(saga);
        } catch (RailPort.RailException e) {
            compensate(saga, "NOTIFY_RAIL", e.getMessage(), paymentId);
        } catch (RuntimeException e) {
            // Failure before the ledger posted needs no compensation.
            fail(saga, "LEDGER_POST", e.getMessage());
        }
        return repository.save(saga);
    }

    private void reserveFunds(SagaInstance saga) {
        saga.transitionTo(SagaState.FUNDS_RESERVED);
        repository.save(saga);
    }

    private void postToLedger(SagaInstance saga, String paymentId) {
        ledger.postPayment(paymentId, saga.getDebitAccount(), saga.getCreditAccount(), saga.getAmount());
        saga.transitionTo(SagaState.LEDGER_POSTED);
        repository.save(saga);
    }

    private void notifyRail(SagaInstance saga) {
        rail.notifyRail(saga.getSettlementId(), saga.getAmount());
        saga.transitionTo(SagaState.RAIL_NOTIFIED);
        repository.save(saga);
    }

    private void complete(SagaInstance saga) {
        saga.transitionTo(SagaState.COMPLETED);
        log.info("Settlement {} completed", saga.getSettlementId());
    }

    private void compensate(SagaInstance saga, String failedStep, String reason, String paymentId) {
        log.warn("Settlement {} failed at {}: {} -- compensating", saga.getSettlementId(), failedStep, reason);
        saga.transitionTo(SagaState.COMPENSATING);
        repository.save(saga);
        ledger.reversePayment(paymentId); // undo the ledger posting
        fail(saga, failedStep, reason);
    }

    private void fail(SagaInstance saga, String failedStep, String reason) {
        saga.setFailureReason(failedStep + ": " + reason);
        saga.transitionTo(SagaState.FAILED);
        log.warn("Settlement {} marked FAILED", saga.getSettlementId());
    }
}
