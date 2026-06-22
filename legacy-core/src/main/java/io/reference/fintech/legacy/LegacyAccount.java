package io.reference.fintech.legacy;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

/** Legacy row shape -- intentionally cryptic column names that the ACL will normalize. */
@Entity
@Table(name = "ACCT_MSTR")
public class LegacyAccount {

    @Id
    @Column(name = "ACCT_NO", length = 20)
    private String acctNo;

    @Column(name = "BAL", precision = 19, scale = 2)
    private BigDecimal bal = BigDecimal.ZERO;

    @Column(name = "STAT_CD", length = 2)
    private String statCd = "AC";

    @Column(name = "ROW_VERS")
    private long rowVers = 0;

    protected LegacyAccount() {
    }

    public LegacyAccount(String acctNo, BigDecimal bal) {
        this.acctNo = acctNo;
        this.bal = bal;
    }

    public void applyDebit(BigDecimal amount) {
        this.bal = this.bal.subtract(amount);
        this.rowVers++;
    }

    public void applyCredit(BigDecimal amount) {
        this.bal = this.bal.add(amount);
        this.rowVers++;
    }

    public String getAcctNo() {
        return acctNo;
    }

    public BigDecimal getBal() {
        return bal;
    }

    public String getStatCd() {
        return statCd;
    }

    public long getRowVers() {
        return rowVers;
    }
}
