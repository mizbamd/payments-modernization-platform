package io.reference.fintech.legacy;

import com.fasterxml.jackson.databind.ObjectMapper;
import io.reference.fintech.events.LegacyAccountChanged;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Service
public class LegacyAccountService {

    private final LegacyAccountRepository accounts;
    private final OutboxRepository outbox;
    private final ObjectMapper mapper;

    public LegacyAccountService(LegacyAccountRepository accounts, OutboxRepository outbox, ObjectMapper mapper) {
        this.accounts = accounts;
        this.outbox = outbox;
        this.mapper = mapper;
    }

    @Transactional
    public LegacyAccount upsert(String acctNo, BigDecimal openingBalance) {
        LegacyAccount account = accounts.findById(acctNo)
                .orElseGet(() -> new LegacyAccount(acctNo, openingBalance));
        accounts.save(account);
        writeOutbox(account);
        return account;
    }

    @Transactional
    public LegacyAccount debit(String acctNo, BigDecimal amount) {
        LegacyAccount account = accounts.findById(acctNo).orElseThrow();
        account.applyDebit(amount);
        accounts.save(account);
        writeOutbox(account);
        return account;
    }

    private void writeOutbox(LegacyAccount account) {
        LegacyAccountChanged event = new LegacyAccountChanged(
                UUID.randomUUID().toString(),
                account.getAcctNo(),
                1,
                Instant.now(),
                account.getAcctNo(),
                account.getBal(),
                account.getStatCd(),
                account.getRowVers());
        try {
            outbox.save(new OutboxEvent(account.getAcctNo(), mapper.writeValueAsString(event)));
        } catch (Exception e) {
            throw new IllegalStateException("Failed to enqueue outbox event", e);
        }
    }
}
