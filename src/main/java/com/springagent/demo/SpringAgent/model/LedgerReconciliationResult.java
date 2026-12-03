package com.springagent.demo.SpringAgent.model;

import java.math.BigDecimal;

public record LedgerReconciliationResult(

        String transactionId,

        BigDecimal totalDebit,

        BigDecimal totalCredit,

        BigDecimal difference,

        boolean balanced,

        String status,

        String message,

        int entryCount

) {}
