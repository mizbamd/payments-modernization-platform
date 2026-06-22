package io.reference.fintech.ledger.projection;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

import java.math.BigDecimal;

/**
 * The read model: a materialized, query-optimized view of account balances projected from the
 * event stream. This is the "Q" in CQRS -- denormalized for fast reads, rebuildable at any time by
 * replaying {@code stored_event}. Losing it is never a data-loss event; it is just a cache miss.
 */
@Entity
@Table(name = "account_balance")
public class AccountBalance {

    @Id
    @Column(name = "account_id", length = 64)
    private String accountId;

    @Column(name = "balance", nullable = false, precision = 19, scale = 4)
    private BigDecimal balance = BigDecimal.ZERO;

    @Column(name = "last_offset", nullable = false)
    private long lastOffset = -1;

    @Version
    @Column(name = "row_version")
    private long rowVersion;

    protected AccountBalance() {
    }

    public AccountBalance(String accountId, BigDecimal balance) {
        this.accountId = accountId;
        this.balance = balance;
    }

    public String getAccountId() {
        return accountId;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    public long getLastOffset() {
        return lastOffset;
    }

    public void setLastOffset(long lastOffset) {
        this.lastOffset = lastOffset;
    }
}
