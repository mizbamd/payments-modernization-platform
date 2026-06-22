package io.reference.fintech.legacy;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Stand-in for a legacy payments monolith. Deliberately uses dated naming (ACCT_NO, STAT_CD) to
 * model the kind of schema the Anti-Corruption Layer must translate. It publishes change-data via a
 * transactional outbox so the new platform can consume legacy state without a risky shared database.
 */
@SpringBootApplication
@EnableScheduling
public class LegacyCoreApplication {

    public static void main(String[] args) {
        SpringApplication.run(LegacyCoreApplication.class, args);
    }
}
