package com.springagent.demo.SpringAgent.service;


import com.springagent.demo.SpringAgent.model.*;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class FailureClassificationService {

    private final TransactionService transactionService;

    private final GatewayService gatewayService;

    private final LedgerReconciliationService reconciliationService;

    public FailureClassificationService(
            TransactionService transactionService,
            GatewayService gatewayService,
            LedgerReconciliationService reconciliationService) {

        this.transactionService = transactionService;
        this.gatewayService = gatewayService;
        this.reconciliationService = reconciliationService;
    }

    public FailureClassificationResult classify(
            String transactionId) {

        PaymentTransaction transaction = transactionService
                .getTransactionById(transactionId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Transaction not found: " + transactionId));

        Optional<GatewayResponse> gatewayOptional =
                gatewayService.getGatewayResponse(transactionId);

        // 1. Check gateway response

        if (gatewayOptional.isEmpty()) {

            return new FailureClassificationResult(
                    transactionId,
                    PaymentFailureType.UNKNOWN_FAILURE,
                    "MEDIUM",
                    "Gateway response is unavailable.",
                    "Verify transaction status with the gateway."
            );
        }

        GatewayResponse gateway = gatewayOptional.get();

        // 2. Check gateway timeout

        if ("TIMEOUT".equalsIgnoreCase(String.valueOf(gateway.gatewayStatus()))
                || gateway.httpStatusCode() == 504) {

            return new FailureClassificationResult(
                    transactionId,
                    PaymentFailureType.GATEWAY_TIMEOUT,
                    "MEDIUM",
                    "Gateway response timed out.",
                    "Verify the final payment status with the gateway."
            );
        }

        // 3. Check insufficient funds

        if ("INSUFFICIENT_FUNDS".equalsIgnoreCase(
                gateway.responseCode())) {

            return new FailureClassificationResult(
                    transactionId,
                    PaymentFailureType.INSUFFICIENT_FUNDS,
                    "LOW",
                    "Customer account has insufficient funds.",
                    "Ask the customer to check the available balance."
            );
        }

        // 4. Check network failure

        if ("NETWORK_ERROR".equalsIgnoreCase(
                gateway.responseCode())) {

            return new FailureClassificationResult(
                    transactionId,
                    PaymentFailureType.NETWORK_FAILURE,
                    "MEDIUM",
                    "Network communication failure occurred.",
                    "Check network and gateway connectivity."
            );
        }

        // 5. Check gateway decline

        if ("FAILED".equalsIgnoreCase(String.valueOf(gateway.gatewayStatus()))
                || "DECLINED".equalsIgnoreCase(String.valueOf(gateway.gatewayStatus()))) {

            return new FailureClassificationResult(
                    transactionId,
                    PaymentFailureType.GATEWAY_DECLINED,
                    "MEDIUM",
                    "Gateway declined the payment.",
                    "Review the gateway decline reason."
            );
        }

        // 6. Verify ledger

        LedgerReconciliationResult ledger =
                reconciliationService.reconcile(transactionId);

        if (!ledger.balanced()) {

            return new FailureClassificationResult(
                    transactionId,
                    PaymentFailureType.LEDGER_MISMATCH,
                    "HIGH",
                    "Debit and credit ledger entries do not match.",
                    "Escalate to the payment operations team."
            );
        }

        // 7. Final classification

        if (transaction.status() == TransactionStatus.SUCCESS
                && "SUCCESS".equalsIgnoreCase(
                String.valueOf(gateway.gatewayStatus()))) {

            return new FailureClassificationResult(
                    transactionId,
                    PaymentFailureType.NO_FAILURE,
                    "NONE",
                    "Payment gateway and ledger checks are successful.",
                    "No immediate action required."
            );
        }

        return new FailureClassificationResult(
                transactionId,
                PaymentFailureType.UNKNOWN_FAILURE,
                "MEDIUM",
                "The payment could not be classified using available information.",
                "Escalate for manual investigation."
        );
    }
}
