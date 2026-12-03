package com.springagent.demo.SpringAgent.tools;



import com.springagent.demo.SpringAgent.model.PaymentInvestigationReport;
import com.springagent.demo.SpringAgent.service.PaymentInvestigationService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class CompletePaymentInvestigationTools {

    private final PaymentInvestigationService investigationService;

    public CompletePaymentInvestigationTools(
            PaymentInvestigationService investigationService) {
        this.investigationService = investigationService;
    }

    @Tool(
            name = "investigate_payment_completely",
            description = """
            Perform a complete payment investigation using a transaction ID.

            This tool collects:
            1. Transaction details.
            2. Customer transaction history.
            3. Payment gateway response.
            4. Ledger entries and reconciliation.
            5. Payment failure classification.

            Returns a structured investigation report containing
            findings, evidence, risk level and recommended next steps.

            Use this tool whenever the user requests a complete
            investigation of a payment transaction.
            """
    )
    public PaymentInvestigationReport investigatePaymentCompletely(
            @ToolParam(description = "Unique payment transaction ID")
            String transactionId) {

        return investigationService.investigate(transactionId);
    }
}

