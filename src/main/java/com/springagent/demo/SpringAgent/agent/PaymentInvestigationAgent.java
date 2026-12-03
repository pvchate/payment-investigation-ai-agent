package com.springagent.demo.SpringAgent.agent;

import com.springagent.demo.SpringAgent.tools.*;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class PaymentInvestigationAgent {

    private final ChatClient chatClient;
    private final PaymentInvestigationTools paymentInvestigationTools;
    private final LedgerVerificationTools ledgerVerificationTools;
    private final GatewayInvestigationTools  gatewayInvestigationTools;
    private final FailureClassificationTools failureClassificationTools;
    private final CompletePaymentInvestigationTools completePaymentInvestigationTools;

    public PaymentInvestigationAgent(
            ChatClient.Builder chatClientBuilder, PaymentInvestigationTools paymentInvestigationTools,
            LedgerVerificationTools ledgerVerificationTools,  GatewayInvestigationTools gatewayInvestigationTools,
            FailureClassificationTools failureClassificationTools, CompletePaymentInvestigationTools completePaymentInvestigationTools
    ) {
        this.chatClient = chatClientBuilder.build();
        this.paymentInvestigationTools = paymentInvestigationTools;
        this.ledgerVerificationTools = ledgerVerificationTools;
        this.gatewayInvestigationTools = gatewayInvestigationTools;
        this.failureClassificationTools = failureClassificationTools;
        this.completePaymentInvestigationTools = completePaymentInvestigationTools;
    }

    public String investigatePayment(String question) {
        return chatClient.prompt()
                .system("""
                        You are an AI Payment investigation agent.
                        
                        Your job is to investigate payment-related questions.
                        
                        For complete payment investigations:
                        1. Always use investigate_payment_completely.
                        2. Base your response only on the returned report.
                        3. Never invent transaction IDs, amounts, gateway responses,
                            ledger entries or investigation findings.
                        4. Explain the overall risk and recommended next steps.
                        5. Do not initiate refunds or modify any financial records.
                        6. For non-payment or non-transaction related questions, respond politely "I don't know"
                        
                        """)
                .user(question)
                .tools(paymentInvestigationTools,
                        ledgerVerificationTools,
                        gatewayInvestigationTools,
                        failureClassificationTools,
                        completePaymentInvestigationTools)
                .call()
                .content();
    }
}
