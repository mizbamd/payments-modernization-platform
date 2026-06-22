package io.reference.fintech.settlement;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

/** Durable saga state. The orchestrator reads/writes this at every step for crash recovery. */
@Entity
@Table(name = "saga_instance")
public class SagaInstance {

    @Id
    @Column(name = "settlement_id", length = 64)
    private String settlementId;

    @Enumerated(EnumType.STRING)
    @Column(name = "state", nullable = false, length = 32)
    private SagaState state = SagaState.STARTED;

    @Column(name = "debit_account", nullable = false)
    private String debitAccount;

    @Column(name = "credit_account", nullable = false)
    private String creditAccount;

    @Column(name = "amount", nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;

    @Column(name = "payment_id")
    private String paymentId;

    @Column(name = "failure_reason")
    private String failureReason;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    protected SagaInstance() {
    }

    public SagaInstance(String settlementId, String debitAccount, String creditAccount, BigDecimal amount) {
        this.settlementId = settlementId;
        this.debitAccount = debitAccount;
        this.creditAccount = creditAccount;
        this.amount = amount;
    }

    public void transitionTo(SagaState next) {
        this.state = next;
        this.updatedAt = Instant.now();
    }

    public String getSettlementId() {
        return settlementId;
    }

    public SagaState getState() {
        return state;
    }

    public String getDebitAccount() {
        return debitAccount;
    }

    public String getCreditAccount() {
        return creditAccount;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getPaymentId() {
        return paymentId;
    }

    public void setPaymentId(String paymentId) {
        this.paymentId = paymentId;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }
}
