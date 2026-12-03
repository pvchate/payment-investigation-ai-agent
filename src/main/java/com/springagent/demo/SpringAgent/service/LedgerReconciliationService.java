package com.springagent.demo.SpringAgent.service;

import com.springagent.demo.SpringAgent.model.LedgerEntry;
import com.springagent.demo.SpringAgent.model.LedgerReconciliationResult;
import com.springagent.demo.SpringAgent.model.LedgerType;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class LedgerReconciliationService {

    private final LedgerService ledgerService;

    public LedgerReconciliationService(LedgerService ledgerService) {
        this.ledgerService = ledgerService;
    }

    public LedgerReconciliationResult reconcile(
            String transactionId) {

        List<LedgerEntry> entries =
                ledgerService.getEntriesByTransactionId(transactionId);

        BigDecimal totalDebit = entries.stream()
                .filter(entry -> entry.type() == LedgerType.DEBIT)
                .map(LedgerEntry::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal totalCredit = entries.stream()
                .filter(entry -> entry.type() == LedgerType.CREDIT)
                .map(LedgerEntry::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal difference = totalDebit.subtract(totalCredit);

        // Case 1: No ledger entries exist
        if (entries.isEmpty()) {
            return new LedgerReconciliationResult(
                    transactionId,
                    totalDebit,
                    totalCredit,
                    difference,
                    false,
                    "NO_ENTRIES",
                    "No ledger entries found. Reconciliation cannot be completed.",
                    0
            );
        }

        // Case 2: Ledger entries exist
        boolean balanced = difference.compareTo(BigDecimal.ZERO) == 0;

        String status = balanced ? "BALANCED" : "MISMATCH";

        String message = balanced
                ? "Debit and credit entries match."
                : "Debit and credit entries do not match.";

        return new LedgerReconciliationResult(
                transactionId,
                totalDebit,
                totalCredit,
                difference,
                balanced,
                status,
                message,
                entries.size()
        );
    }
}
