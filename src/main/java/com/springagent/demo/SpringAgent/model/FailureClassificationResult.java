package com.springagent.demo.SpringAgent.model;


public record FailureClassificationResult(

        String transactionId,

        PaymentFailureType failureType,

        String severity,

        String explanation,

        String recommendedAction

) {}