package io.reference.fintech.ledger.command;

import java.math.BigDecimal;

/** Command to move funds between two accounts. {@code paymentId} is the idempotency key. */
public record PostPaymentCommand(
        String paymentId,
        String debitAccount,
        String creditAccount,
        BigDecimal amount,
        String currency,
        String correlationId
) {
}
