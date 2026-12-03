package com.springagent.demo.SpringAgent.controller;

import com.springagent.demo.SpringAgent.agent.PaymentInvestigationAgent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments/investigate/v1")
public class PaymentInvestigationController {

    private final PaymentInvestigationAgent  paymentInvestigationAgent;

    public PaymentInvestigationController(PaymentInvestigationAgent paymentInvestigationAgent) {
        this.paymentInvestigationAgent = paymentInvestigationAgent;
    }

    @GetMapping()
    public String investigate(@RequestParam String question) {
        return paymentInvestigationAgent.investigatePayment(question);
    }
}
