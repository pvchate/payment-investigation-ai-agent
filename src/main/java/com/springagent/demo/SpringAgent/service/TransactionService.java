package com.springagent.demo.SpringAgent.service;

import com.springagent.demo.SpringAgent.model.PaymentTransaction;
import com.springagent.demo.SpringAgent.model.TransactionStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class TransactionService {

    private final List<PaymentTransaction> transactions;

    public TransactionService() {

        this.transactions = List.of(

                new PaymentTransaction(
                        "TXN1001",
                        "CUST101",
                        "BEN201",
                        new BigDecimal("5000"),
                        TransactionStatus.FAILED,
                        "RAZORPAY",
                        "RP10001",
                        LocalDateTime.now().minusDays(1)
                ),

                new PaymentTransaction(
                        "TXN1002",
                        "CUST102",
                        "BEN202",
                        new BigDecimal("2500"),
                        TransactionStatus.SUCCESS,
                        "RAZORPAY",
                        "RP10002",
                        LocalDateTime.now().minusHours(2)
                ),

                new PaymentTransaction(
                        "TXN2001",
                        "CUST103",
                        "BEN203",
                        new BigDecimal("10000"),
                        TransactionStatus.SUCCESS,
                        "PAYU",
                        "PU20001",
                        LocalDateTime.now().minusMinutes(10)
                ),

                new PaymentTransaction(
                        "TXN2002",
                        "CUST103",
                        "BEN203",
                        new BigDecimal("10000"),
                        TransactionStatus.SUCCESS,
                        "PAYU",
                        "PU20002",
                        LocalDateTime.now().minusMinutes(9)
                )

        );
    }

    public Optional<PaymentTransaction> getTransactionById(
            String transactionId) {

        return transactions.stream()
                .filter(txn ->
                        txn.transactionId().equals(transactionId))
                .findFirst();
    }

    public List<PaymentTransaction> getTransactionsByCustomerId(
            String customerId) {

        return transactions.stream()
                .filter(txn ->
                        txn.customerId().equals(customerId))
                .toList();
    }
}

