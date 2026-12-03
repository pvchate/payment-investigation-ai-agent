package com.springagent.demo.SpringAgent.tools;


import com.springagent.demo.SpringAgent.model.FailureClassificationResult;
import com.springagent.demo.SpringAgent.service.FailureClassificationService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

@Component
public class FailureClassificationTools {

    private final FailureClassificationService classificationService;

    public FailureClassificationTools(
            FailureClassificationService classificationService) {

        this.classificationService = classificationService;
    }

    @Tool(
            name = "classify_payment_failure",
            description = """
            Classify a payment transaction using deterministic
            Java business rules.

            Checks gateway responses, payment status and ledger
            reconciliation.

            Returns failure category, severity, explanation
            and recommended action.

            Use this tool when the user asks why a payment failed
            or requests a payment investigation classification.
            """
    )
    public FailureClassificationResult classifyPayment(

            @ToolParam(description = "Unique payment transaction ID")
            String transactionId) {

        return classificationService.classify(transactionId);
    }
}
