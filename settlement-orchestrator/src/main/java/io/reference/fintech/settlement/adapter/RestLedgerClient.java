package io.reference.fintech.settlement.adapter;

import io.reference.fintech.settlement.port.LedgerPort;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.Map;

/** HTTP adapter that fulfils {@link LedgerPort} by calling the ledger-service REST API. */
@Component
public class RestLedgerClient implements LedgerPort {

    private final RestClient restClient;

    public RestLedgerClient(RestClient ledgerRestClient) {
        this.restClient = ledgerRestClient;
    }

    @Override
    public void postPayment(String paymentId, String debitAccount, String creditAccount, BigDecimal amount) {
        restClient.post()
                .uri("/api/payments")
                .body(Map.of(
                        "paymentId", paymentId,
                        "debitAccount", debitAccount,
                        "creditAccount", creditAccount,
                        "amount", amount,
                        "currency", "USD",
                        "correlationId", paymentId))
                .retrieve()
                .toBodilessEntity();
    }

    @Override
    public void reversePayment(String paymentId) {
        restClient.post()
                .uri("/api/payments/{id}/reverse", paymentId)
                .retrieve()
                .toBodilessEntity();
    }
}
