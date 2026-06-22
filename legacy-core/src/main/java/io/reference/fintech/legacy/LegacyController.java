package io.reference.fintech.legacy;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Map;

/** The legacy REST surface the strangler gateway proxies and gradually replaces. */
@RestController
@RequestMapping("/legacy")
public class LegacyController {

    private final LegacyAccountService service;
    private final LegacyAccountRepository accounts;

    public LegacyController(LegacyAccountService service, LegacyAccountRepository accounts) {
        this.service = service;
        this.accounts = accounts;
    }

    @PostMapping("/accounts/{acctNo}")
    public LegacyAccount open(@PathVariable String acctNo,
                              @RequestParam(defaultValue = "0") BigDecimal opening) {
        return service.upsert(acctNo, opening);
    }

    @PostMapping("/accounts/{acctNo}/debit")
    public LegacyAccount debit(@PathVariable String acctNo, @RequestParam BigDecimal amount) {
        return service.debit(acctNo, amount);
    }

    @GetMapping("/accounts/{acctNo}")
    public Map<String, Object> get(@PathVariable String acctNo) {
        return accounts.findById(acctNo)
                .map(a -> Map.<String, Object>of(
                        "acctNo", a.getAcctNo(),
                        "bal", a.getBal(),
                        "statCd", a.getStatCd(),
                        "rowVers", a.getRowVers(),
                        "servedBy", "LEGACY"))
                .orElse(Map.of("error", "not_found"));
    }
}
