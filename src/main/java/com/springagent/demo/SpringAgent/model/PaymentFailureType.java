package com.springagent.demo.SpringAgent.model;

public enum PaymentFailureType {

    NO_FAILURE,

    GATEWAY_TIMEOUT,

    GATEWAY_DECLINED,

    INSUFFICIENT_FUNDS,

    NETWORK_FAILURE,

    LEDGER_MISMATCH,

    POTENTIAL_DUPLICATE,

    UNKNOWN_FAILURE

}