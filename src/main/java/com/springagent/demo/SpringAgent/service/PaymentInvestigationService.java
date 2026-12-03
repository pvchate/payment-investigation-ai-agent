package com.springagent.demo.SpringAgent.service;

import com.springagent.demo.SpringAgent.model.*;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class PaymentInvestigationService {

    private final TransactionService transactionService;
    private final GatewayService gatewayService;
    private final LedgerService ledgerService;
    private final LedgerReconciliationService reconciliationService;
    private final FailureClassificationService failureClassificationService;

    public PaymentInvestigationService(
            TransactionService transactionService,
            GatewayService gatewayService,
            LedgerService ledgerService,
            LedgerReconciliationService reconciliationService,
            FailureClassificationService failureClassificationService) {

        this.transactionService = transactionService;
        this.gatewayService = gatewayService;
        this.ledgerService = ledgerService;
        this.reconciliationService = reconciliationService;
        this.failureClassificationService = failureClassificationService;
    }

    public PaymentInvestigationReport investigate(String transactionId) {

        // 1. Retrieve transaction details
        PaymentTransaction transaction = transactionService
                .getTransactionById(transactionId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Transaction not found: " + transactionId));

        // 2. Retrieve customer transaction history
        List<PaymentTransaction> customerHistory =
                transactionService.getTransactionsByCustomerId(
                        transaction.customerId());

        // 3. Retrieve gateway response
        GatewayResponse gatewayResponse = gatewayService
                .getGatewayResponse(transactionId)
                .orElse(null);

        // 4. Retrieve ledger entries
        List<LedgerEntry> ledgerEntries =
                ledgerService.getEntriesByTransactionId(transactionId);

        // 5. Perform ledger reconciliation
        LedgerReconciliationResult reconciliation =
                reconciliationService.reconcile(transactionId);

        // 6. Classify payment failure
        FailureClassificationResult classification =
                failureClassificationService.classify(transactionId);

        // 7. Generate findings
        List<String> findings = new ArrayList<>();

        findings.add("Payment status: " + transaction.status());

        if (gatewayResponse == null) {
            findings.add("Gateway response is unavailable.");
        } else {
            findings.add("Gateway status: " + gatewayResponse.gatewayStatus());
        }

        findings.add("Ledger status: " + reconciliation.status());

        findings.add("Failure classification: "
                + classification.failureType());

        // 8. Collect supporting evidence
        List<String> evidence = new ArrayList<>();

        evidence.add("Transaction ID: " + transaction.transactionId());
        evidence.add("Customer ID: " + transaction.customerId());
        evidence.add("Amount: " + transaction.amount());
        evidence.add("Customer transaction count: "
                + customerHistory.size());
        evidence.add("Ledger debit: " + reconciliation.totalDebit());
        evidence.add("Ledger credit: " + reconciliation.totalCredit());

        if (gatewayResponse != null) {
            evidence.add("Gateway response code: "
                    + gatewayResponse.responseCode());

            evidence.add("Gateway reference ID: "
                    + gatewayResponse.gatewayReferenceId());
        }

        // 9. Determine overall risk
        String overallRisk = determineRisk(
                reconciliation,
                classification
        );

        // 10. Recommended next steps
        List<String> nextSteps = List.of(
                classification.recommendedAction()
        );

        // 11. Return complete investigation report
        return new PaymentInvestigationReport(
                transactionId,
                transaction,
                customerHistory,
                gatewayResponse,
                ledgerEntries,
                reconciliation,
                classification,
                overallRisk,
                findings,
                evidence,
                nextSteps
        );
    }

    private String determineRisk(
            LedgerReconciliationResult reconciliation,
            FailureClassificationResult classification) {

        if (!reconciliation.balanced()
                || "HIGH".equalsIgnoreCase(classification.severity())) {
            return "HIGH";
        }

        if ("MEDIUM".equalsIgnoreCase(classification.severity())) {
            return "MEDIUM";
        }

        return "LOW";
    }
}


