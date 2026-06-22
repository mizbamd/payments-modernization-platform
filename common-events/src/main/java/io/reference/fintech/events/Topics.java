package io.reference.fintech.events;

/** Canonical topic names shared by every service on the backbone. */
public final class Topics {

    private Topics() {
    }

    /** Ledger domain events (PaymentPosted, PaymentReversed). Keyed by account id. */
    public static final String LEDGER_EVENTS = "ledger.events.v1";

    /** Settlement saga lifecycle events. Keyed by settlement id. */
    public static final String SETTLEMENT_EVENTS = "settlement.events.v1";

    /** CDC stream from the legacy core's outbox. Keyed by legacy account no. */
    public static final String LEGACY_CDC = "legacy.account.cdc.v1";
}
