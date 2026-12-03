package com.springagent.demo.SpringAgent.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record LedgerEntry(
        String transactionId,
        String accountId,
        BigDecimal amount,
        LedgerType type,
        LocalDateTime createdAt

) {}
