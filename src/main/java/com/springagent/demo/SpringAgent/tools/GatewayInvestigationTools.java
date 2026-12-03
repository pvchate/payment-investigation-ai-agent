package com.springagent.demo.SpringAgent.tools;

import com.springagent.demo.SpringAgent.model.GatewayResponse;
import com.springagent.demo.SpringAgent.service.GatewayService;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class GatewayInvestigationTools {

    private final GatewayService gatewayService;

    public GatewayInvestigationTools(
            GatewayService gatewayService) {

        this.gatewayService = gatewayService;
    }

    @Tool(
            name = "get_gateway_response",
            description = """
            Retrieve the payment gateway response for a transaction.

            Returns gateway name, HTTP status code, gateway status,
            response code, response message and gateway reference ID.

            Use this tool when investigating gateway failures,
            payment timeouts, declined payments or gateway errors.
            """
    )
    public GatewayResponse getGatewayResponse(

            @ToolParam(
                    description = "Unique payment transaction ID"
            )
            String transactionId) {

        return gatewayService
                .getGatewayResponse(transactionId)
                .orElse(null);
    }
}
