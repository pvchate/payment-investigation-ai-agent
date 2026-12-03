package com.springagent.demo.SpringAgent.service;


import com.springagent.demo.SpringAgent.model.GatewayResponse;
import com.springagent.demo.SpringAgent.model.GatewayStatus;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class GatewayService {

    private final List<GatewayResponse> responses;

    public GatewayService() {

        this.responses = List.of(

                // TXN1001: Gateway timeout

                new GatewayResponse(
                        "TXN1001",
                        "RAZORPAY",
                        "RP10001",
                        504,
                        GatewayStatus.TIMEOUT,
                        "GATEWAY_TIMEOUT",
                        "Gateway response timeout",
                        LocalDateTime.now().minusDays(1)
                ),

                // TXN1002: Successful gateway response

                new GatewayResponse(
                        "TXN1002",
                        "RAZORPAY",
                        "RP10002",
                        200,
                        GatewayStatus.SUCCESS,
                        "PAYMENT_SUCCESS",
                        "Payment processed successfully",
                        LocalDateTime.now().minusHours(2)
                ),

                // TXN2001: Successful PayU response

                new GatewayResponse(
                        "TXN2001",
                        "PAYU",
                        "PU20001",
                        200,
                        GatewayStatus.SUCCESS,
                        "00",
                        "Transaction successful",
                        LocalDateTime.now().minusMinutes(10)
                ),

                // TXN2002: Successful PayU response

                new GatewayResponse(
                        "TXN2002",
                        "PAYU",
                        "PU20002",
                        200,
                        GatewayStatus.SUCCESS,
                        "00",
                        "Transaction successful",
                        LocalDateTime.now().minusMinutes(9)
                )
        );
    }

    public Optional<GatewayResponse> getGatewayResponse(
            String transactionId) {

        return responses.stream()
                .filter(response ->
                        response.transactionId().equals(transactionId))
                .findFirst();
    }
}
