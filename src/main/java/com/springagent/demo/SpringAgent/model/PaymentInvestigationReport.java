package com.springagent.demo.SpringAgent.model;


import java.util.List;

public record PaymentInvestigationReport(

        String transactionId,

        PaymentTransaction transaction,

        List<PaymentTransaction> customerTransactionHistory,

        GatewayResponse gatewayResponse,

        List<LedgerEntry> ledgerEntries,

        LedgerReconciliationResult ledgerReconciliation,

        FailureClassificationResult failureClassification,

        String overallRisk,

        List<String> findings,

        List<String> evidence,

        List<String> recommendedNextSteps

) {}

