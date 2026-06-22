package io.reference.fintech.settlement;

/** Lifecycle states for the settlement saga. Persisted so an instance survives a crash/restart. */
public enum SagaState {
    STARTED,
    FUNDS_RESERVED,
    LEDGER_POSTED,
    RAIL_NOTIFIED,
    COMPLETED,
    COMPENSATING,
    FAILED
}
