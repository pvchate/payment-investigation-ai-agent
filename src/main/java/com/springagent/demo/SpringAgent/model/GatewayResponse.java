package com.springagent.demo.SpringAgent.model;

import java.time.LocalDateTime;

public record GatewayResponse(

        String transactionId,

        String gatewayName,

        String gatewayReferenceId,

        int httpStatusCode,

        GatewayStatus gatewayStatus,

        String responseCode,

        String responseMessage,

        LocalDateTime responseTime

) {}