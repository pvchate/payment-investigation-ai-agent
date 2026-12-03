package com.springagent.demo.SpringAgent.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PaymentTransaction(

        String transactionId,

        String customerId,

        String beneficiaryId,

        BigDecimal amount,

        TransactionStatus status,

        String gatewayName,

        String gatewayReferenceId,

        LocalDateTime createdAt

) {
}
