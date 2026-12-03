package com.springagent.demo.SpringAgent.tools;

import com.springagent.demo.SpringAgent.model.PaymentTransaction;
import com.springagent.demo.SpringAgent.service.TransactionService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PaymentInvestigationTools {

    private final TransactionService service;

    public PaymentInvestigationTools(TransactionService service) {
        this.service = service;
    }

    @Tool(
            name = "get_transaction_details_by_transactionId",
            description = """
            Retrieve payment transaction details using
            the transaction ID. Returns customer ID,
            beneficiary ID, amount, payment status,
            gateway name and gateway reference ID.
            Use this tool when investigating a specific
            payment transaction.
            """
    )
    public PaymentTransaction getTransactionDetailsByTransactionId(

            @ToolParam(
                    description = "Unique payment transaction ID"
            )
            String transactionId

    ) {

        return service
                .getTransactionById(transactionId)
                .orElse(null);
    }

    @Tool(name = "get_customer_transactions_by_customerId",
    description = """
            Retrieve all payment transaction details for a customer by given customer id.
            Use this tool when the user wants to investigate multiple payments,view customer
            transaction history or to identify potential repeated transactions.
            """)
    public List<PaymentTransaction> getTransactionDetailsByCustomerId(
            @ToolParam(description = "Unique Customer ID") String customerId
    ) {
        return service.getTransactionsByCustomerId(customerId);
    }
}
