package io.reference.fintech.settlement.adapter;

import io.reference.fintech.settlement.port.RailPort;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * Stand-in for an external settlement rail. Deterministically rejects any settlement whose id starts
 * with "fail-" so the saga's compensation path can be demonstrated end-to-end without real chaos.
 */
@Component
public class MockRailClient implements RailPort {

    @Override
    public void notifyRail(String settlementId, BigDecimal amount) {
        if (settlementId != null && settlementId.startsWith("fail-")) {
            throw new RailException("rail rejected settlement " + settlementId);
        }
    }
}
