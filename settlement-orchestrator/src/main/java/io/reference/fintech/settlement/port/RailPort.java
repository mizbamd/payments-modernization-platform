package io.reference.fintech.settlement.port;

import java.math.BigDecimal;

/** Outbound port to an external settlement rail (ACH/wire/card network). May fail; saga compensates. */
public interface RailPort {

    void notifyRail(String settlementId, BigDecimal amount);

    class RailException extends RuntimeException {
        public RailException(String message) {
            super(message);
        }
    }
}
