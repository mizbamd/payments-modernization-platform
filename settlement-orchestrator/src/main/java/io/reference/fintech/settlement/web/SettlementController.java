package io.reference.fintech.settlement.web;

import io.reference.fintech.settlement.SagaInstance;
import io.reference.fintech.settlement.SettlementSaga;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/api/settlements")
public class SettlementController {

    private final SettlementSaga saga;

    public SettlementController(SettlementSaga saga) {
        this.saga = saga;
    }

    public record StartSettlement(
            String settlementId,
            @NotNull String debitAccount,
            @NotNull String creditAccount,
            @NotNull BigDecimal amount) {
    }

    @PostMapping
    public SagaInstance start(@RequestBody StartSettlement req) {
        String id = req.settlementId() == null ? "set-" + UUID.randomUUID() : req.settlementId();
        return saga.run(id, req.debitAccount(), req.creditAccount(), req.amount());
    }
}
