package com.springagent.demo.SpringAgent.tools;

import com.springagent.demo.SpringAgent.model.LedgerEntry;
import com.springagent.demo.SpringAgent.model.LedgerReconciliationResult;
import com.springagent.demo.SpringAgent.service.LedgerReconciliationService;
import com.springagent.demo.SpringAgent.service.LedgerService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class LedgerVerificationTools {

    private final LedgerService ledgerService;
    private final LedgerReconciliationService reconciliationService;

    public LedgerVerificationTools(LedgerService ledgerService, LedgerReconciliationService reconciliationService) {
        this.ledgerService = ledgerService;
        this.reconciliationService = reconciliationService;
    }

    @Tool(
            name = "get_ledger_entries",
            description = """
            Retrieve all ledger entries associated with
            a payment transaction ID.

            Returns debit and credit entries, account IDs,
            amounts and timestamps.

            Use this tool when verifying whether a payment
            was correctly debited and credited.
            """
    )
    public List<LedgerEntry> getLedgerEntries(

            @ToolParam(
                    description = "Unique payment transaction ID"
            )
            String transactionId) {

        return ledgerService
                .getEntriesByTransactionId(transactionId);
    }

    @Tool(
            name = "reconcile_payment_ledger",
            description = """
        Perform deterministic ledger reconciliation
        for a payment transaction.

        Calculates total debit, total credit and
        the difference using Java business logic.

        Use this tool when investigating whether
        the payment ledger balances correctly.
        """
    )
    public LedgerReconciliationResult reconcilePaymentLedger(

            @ToolParam(description = "Unique payment transaction ID")
            String transactionId) {

        return reconciliationService.reconcile(transactionId);
    }
}
