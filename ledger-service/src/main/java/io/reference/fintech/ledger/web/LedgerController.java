package io.reference.fintech.ledger.web;

import io.reference.fintech.events.PaymentPosted;
import io.reference.fintech.ledger.command.InsufficientFundsException;
import io.reference.fintech.ledger.command.LedgerCommandService;
import io.reference.fintech.ledger.command.PostPaymentCommand;
import io.reference.fintech.ledger.projection.BalanceProjector;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Map;

/**
 * Command and query endpoints are intentionally on the same controller for demo ergonomics, but
 * they hit separate models (write = event store, read = balance projection), which is the essence
 * of CQRS. In production these are commonly separate deployables scaled independently.
 */
@RestController
@RequestMapping("/api")
public class LedgerController {

    private final LedgerCommandService commands;
    private final BalanceProjector projector;

    public LedgerController(LedgerCommandService commands, BalanceProjector projector) {
        this.commands = commands;
        this.projector = projector;
    }

    public record PostPaymentRequest(
            @NotNull String paymentId,
            @NotNull String debitAccount,
            @NotNull String creditAccount,
            @NotNull @Positive BigDecimal amount,
            String currency,
            String correlationId) {
    }

    @PostMapping("/payments")
    public ResponseEntity<PaymentPosted> post(@Valid @RequestBody PostPaymentRequest req) {
        PaymentPosted result = commands.postPayment(new PostPaymentCommand(
                req.paymentId(), req.debitAccount(), req.creditAccount(),
                req.amount(),
                req.currency() == null ? "USD" : req.currency(),
                req.correlationId()));
        return ResponseEntity.status(HttpStatus.CREATED).body(result);
    }

    @PostMapping("/payments/{paymentId}/reverse")
    public ResponseEntity<?> reverse(@PathVariable String paymentId) {
        return ResponseEntity.ok(commands.reversePayment(paymentId, "manual-reversal", paymentId));
    }

    @GetMapping("/accounts/{accountId}/balance")
    public Map<String, Object> balance(@PathVariable String accountId) {
        return Map.of("accountId", accountId, "balance", commands.currentBalance(accountId));
    }

    @PostMapping("/admin/rebuild-projection")
    public Map<String, Object> rebuild() {
        return Map.of("eventsApplied", projector.rebuild(), "balances", projector.snapshot());
    }

    @ExceptionHandler(InsufficientFundsException.class)
    public ResponseEntity<Map<String, String>> handleInsufficientFunds(InsufficientFundsException e) {
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                .body(Map.of("error", "insufficient_funds", "message", e.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> handleBadRequest(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("error", "bad_request", "message", e.getMessage()));
    }
}
