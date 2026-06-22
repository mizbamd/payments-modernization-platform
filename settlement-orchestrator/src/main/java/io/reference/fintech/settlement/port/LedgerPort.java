package io.reference.fintech.settlement.port;

import java.math.BigDecimal;

/** Outbound port to the ledger service. Keeps the saga independent of HTTP/transport details. */
public interface LedgerPort {

    /** Posts the payment. The {@code paymentId} makes this safe to retry. */
    void postPayment(String paymentId, String debitAccount, String creditAccount, BigDecimal amount);

    /** Compensating action: reverses a previously posted payment. */
    void reversePayment(String paymentId);
}
