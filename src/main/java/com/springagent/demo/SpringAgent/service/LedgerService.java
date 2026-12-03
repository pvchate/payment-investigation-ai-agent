package com.springagent.demo.SpringAgent.service;

import com.springagent.demo.SpringAgent.model.LedgerEntry;
import com.springagent.demo.SpringAgent.model.LedgerType;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class LedgerService {

    private final List<LedgerEntry> ledgerEntries;

    public LedgerService() {

        this.ledgerEntries = List.of(

                // TXN2001: Correct ledger entries

                new LedgerEntry(
                        "TXN2001",
                        "ACC101",
                        new BigDecimal("10000"),
                        LedgerType.DEBIT,
                        LocalDateTime.now().minusMinutes(10)
                ),

                new LedgerEntry(
                        "TXN2001",
                        "ACC201",
                        new BigDecimal("10000"),
                        LedgerType.CREDIT,
                        LocalDateTime.now().minusMinutes(10)
                ),

                // TXN2002: Ledger mismatch
                // Customer debited, beneficiary not credited

                new LedgerEntry(
                        "TXN2002",
                        "ACC101",
                        new BigDecimal("10000"),
                        LedgerType.DEBIT,
                        LocalDateTime.now().minusMinutes(9)
                )
        );
    }

    public List<LedgerEntry> getEntriesByTransactionId(
            String transactionId) {

        return ledgerEntries.stream()
                .filter(entry ->
                        entry.transactionId().equals(transactionId))
                .toList();
    }
}