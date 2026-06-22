package io.reference.fintech.legacy;

import org.springframework.data.jpa.repository.JpaRepository;

public interface LegacyAccountRepository extends JpaRepository<LegacyAccount, String> {
}
