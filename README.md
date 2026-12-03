# Payment Investigation AI Agent

An AI-powered payment investigation backend built with **Java 21**,
**Spring Boot**, **Spring AI**, and **Google Gemini**.

The application accepts a payment-investigation question in natural
language. Gemini determines which registered Java tools are relevant,
Spring AI executes those tools, and the model uses their results to
produce a human-readable investigation response.

This project demonstrates an **LLM-driven tool-calling AI agent**
integrated into a Spring Boot application.

------------------------------------------------------------------------

## Table of Contents

-   [Overview](#overview)
-   [What the Agent Can Do](#what-the-agent-can-do)
-   [Architecture](#architecture)
-   [How the Agent Works](#how-the-agent-works)
-   [Registered AI Tools](#registered-ai-tools)
-   [Payment Investigation Workflow](#payment-investigation-workflow)
-   [Technology Stack](#technology-stack)
-   [Project Structure](#project-structure)
-   [API Usage](#api-usage)
-   [Example Questions](#example-questions)
-   [Configuration and Running the
    Project](#configuration-and-running-the-project)
-   [Current Scope and Limitations](#current-scope-and-limitations)
-   [Possible Future Enhancements](#possible-future-enhancements)

------------------------------------------------------------------------

## Overview

Payment systems can encounter failures such as gateway timeouts,
declined transactions, network errors, and ledger inconsistencies.
Investigating these issues often requires checking multiple sources of
information.

This project provides an AI-assisted investigation workflow. A user
submits a question about a payment transaction, and the agent can use
registered tools to retrieve transaction details, inspect customer
transaction history, retrieve gateway responses, verify ledger entries,
reconcile debit and credit amounts, and classify payment failures.

The investigation logic is implemented in Java services. The AI model
helps interpret the user's request, select the appropriate tools, and
explain the results.

> **Important:** This project currently uses mock, in-memory payment
> data. It is a portfolio and learning project, not a production
> payment-processing system.

## What the Agent Can Do

-   Retrieve payment transaction details using a transaction ID.
-   Retrieve a customer's transaction history.
-   Fetch gateway response information.
-   Retrieve ledger entries for a payment.
-   Reconcile debit and credit ledger entries using deterministic Java
    logic.
-   Classify payment failures using Java business rules.
-   Run a consolidated payment investigation and return a structured
    investigation report.
-   Explain investigation findings in response to natural-language
    questions.

## Architecture

``` mermaid
flowchart TD
    A[User / Postman] --> B[PaymentInvestigationController]
    B --> C[PaymentInvestigationAgent]
    C --> D[Spring AI ChatClient]
    D <--> E[Google Gemini]
    D --> F[Registered Java Tool Beans]

    F --> G[PaymentInvestigationTools]
    F --> H[LedgerVerificationTools]
    F --> I[GatewayInvestigationTools]
    F --> J[FailureClassificationTools]
    F --> K[CompletePaymentInvestigationTools]

    G --> L[TransactionService]
    H --> M[Ledger Services]
    I --> N[GatewayService]
    J --> O[FailureClassificationService]
    K --> P[PaymentInvestigationService]

    P --> L
    P --> M
    P --> N
    P --> O
```

## How the Agent Works

The central agent is implemented in `PaymentInvestigationAgent` using
Spring AI's `ChatClient`.

At a high level, the interaction works as follows:

1.  The user submits a natural-language investigation question through
    the REST API.
2.  `PaymentInvestigationController` passes the question to
    `PaymentInvestigationAgent`.
3.  The agent sends the question, system instructions, and registered
    tool definitions to Gemini through Spring AI.
4.  Gemini decides whether one or more tools are required.
5.  Spring AI invokes the selected Java tool methods and makes their
    results available to the model.
6.  The model can request additional tools when needed.
7.  The model produces a final response, which is returned by the API.

Spring AI manages the tool-calling interaction. The application does not
implement a separate, custom Java autonomous-planning loop.

### Is this an AI agent?

Yes. This is an **LLM-driven tool-calling agent**: the model can select
registered Java tools based on the user's natural-language request, and
use tool results to formulate its response.

It is not a multi-agent system or a custom autonomous agent framework
with persistent memory and an independent planning engine. Those
capabilities are outside the current project scope.

## Registered AI Tools

The application registers exactly five tool beans with the `ChatClient`:

``` java
.tools(
    paymentInvestigationTools,
    ledgerVerificationTools,
    gatewayInvestigationTools,
    failureClassificationTools,
    completePaymentInvestigationTools
)
```

These five beans expose seven tool methods.

  ------------------------------------------------------------------------------------------------
  Tool bean                             Tool method                        Responsibility
  ------------------------------------- ---------------------------------- -----------------------
  `PaymentInvestigationTools`           `get_transaction_details`          Retrieves a payment
                                                                           using its transaction
                                                                           ID.

  `PaymentInvestigationTools`           `get_customer_transactions`        Retrieves transaction
                                                                           history for a customer.

  `LedgerVerificationTools`             `get_ledger_entries`               Retrieves ledger
                                                                           entries for a
                                                                           transaction.

  `LedgerVerificationTools`             `reconcile_payment_ledger`         Reconciles debit and
                                                                           credit entries using
                                                                           Java logic.

  `GatewayInvestigationTools`           `get_gateway_response`             Retrieves the payment
                                                                           gateway response.

  `FailureClassificationTools`          `classify_payment_failure`         Classifies a payment
                                                                           failure using Java
                                                                           business rules.

  `CompletePaymentInvestigationTools`   `investigate_payment_completely`   Runs the consolidated
                                                                           investigation service
                                                                           and returns a
                                                                           structured report.
  ------------------------------------------------------------------------------------------------

### Why keep both individual tools and a consolidated tool?

The individual tools let the model choose specific investigation
operations based on the question.

The consolidated `investigate_payment_completely` tool provides a single
entry point for a full investigation. Its Java service coordinates the
required checks in a defined workflow.

Both approaches are available in the current implementation.

## Payment Investigation Workflow

The consolidated investigation service performs the implemented checks:

1.  Fetches the transaction details.
2.  Retrieves the customer's transaction history.
3.  Retrieves the gateway response.
4.  Retrieves the transaction's ledger entries.
5.  Reconciles the ledger entries.
6.  Classifies the payment outcome or failure.
7.  Builds a `PaymentInvestigationReport` containing the available
    transaction data, reconciliation result, classification, findings,
    evidence, overall risk, and recommended next steps.

The report contains the results of the checks that are currently
implemented. Duplicate-payment detection is not part of this workflow.

## Technology Stack

-   **Language:** Java 21
-   **Backend:** Spring Boot
-   **AI integration:** Spring AI
-   **LLM:** Google Gemini
-   **Build tool:** Maven
-   **API testing:** Postman

Use the exact Spring Boot and Spring AI versions declared in the
project's `pom.xml`.

## Project Structure

The following is a representative structure. Keep your actual package
names and filenames if they differ.

``` text
src
└── main
    ├── java
    │   └── com
    │       └── example
    │           └── paymentagent
    │               ├── controller
    │               │   └── PaymentInvestigationController.java
    │               ├── agent
    │               │   └── PaymentInvestigationAgent.java
    │               ├── tools
    │               │   ├── PaymentInvestigationTools.java
    │               │   ├── LedgerVerificationTools.java
    │               │   ├── GatewayInvestigationTools.java
    │               │   ├── FailureClassificationTools.java
    │               │   └── CompletePaymentInvestigationTools.java
    │               ├── service
    │               │   ├── TransactionService.java
    │               │   ├── LedgerService.java
    │               │   ├── GatewayService.java
    │               │   ├── LedgerReconciliationService.java
    │               │   ├── FailureClassificationService.java
    │               │   └── PaymentInvestigationService.java
    │               ├── model
    │               │   ├── PaymentTransaction.java
    │               │   ├── LedgerEntry.java
    │               │   ├── GatewayResponse.java
    │               │   ├── LedgerReconciliationResult.java
    │               │   ├── FailureClassificationResult.java
    │               │   └── PaymentInvestigationReport.java
    │               └── PaymentAgentApplication.java
    └── resources
        └── application.properties
```

## API Usage

### Endpoint

``` http
GET /api/payments/investigate/v1?question={your-question}
```

### Example request

``` http
http://localhost:8080/api/payments/investigate/v1?question=Investigate transaction TXN2002.
Check its transaction details and reconcile its ledger.
Explain any financial discrepancies.
```

You can also send the URL through Postman:

``` text
http://localhost:8080/api/payments/investigate/v1?question=Investigate payment TXN1001
```

The exact response depends on the question, the mock data, the tools
selected by Gemini, and the results returned by the Java services.

## Example Questions

Try questions such as:

``` text
Investigate payment TXN1001.
```

``` text
Get the transaction details for TXN2001.
```

``` text
Check the ledger entries for TXN2002 and tell me whether the ledger is balanced.
```

``` text
Check the gateway response for TXN1001 and explain the failure.
```

``` text
Perform a complete investigation of payment TXN2001 and summarize the findings.
```

``` text
Show the transaction history for customer CUST103.
```

## Configuration and Running the Project

### Prerequisites

-   Java 21
-   Maven (or the Maven wrapper included with the project)
-   A Google Gemini API key
-   Postman or another HTTP client

### 1. Clone the repository

Clone it using:

``` bash
git clone https://github.com/pvchate/payment-investigation-ai-agent.git
cd <your-repository>
```



### 2. Configure the Gemini API key

Set your API key in the configuration expected by your Spring AI Google
GenAI dependency.

For example, if your `application.properties` uses the
`spring.ai.google.genai.api-key` property, configure it with an
environment variable:

``` properties
spring.ai.google.genai.api-key=${GEMINI_API_KEY}
```

Set the environment variable before starting the application.

**Windows PowerShell:**

``` powershell
$env:GEMINI_API_KEY="your-api-key"
```

**macOS / Linux:**

``` bash
export GEMINI_API_KEY="your-api-key"
```

Check your actual `application.properties` and dependency configuration.
Property names can vary between Spring AI model starters and versions.


### 3. Run the application

Using the Maven wrapper:

**Windows:**

``` powershell
.\mvnw.cmd spring-boot:run
```

**macOS / Linux:**

``` bash
./mvnw spring-boot:run
```

Or, if Maven is installed:

``` bash
mvn spring-boot:run
```

### 4. Test the API

Once the application has started, call:

``` http
GET http://localhost:8080/api/payments/investigate/v1?question=Investigate payment TXN1001
```

## Current Scope and Limitations

This repository demonstrates Spring AI tool calling and
payment-investigation logic. The current implementation has the
following limitations:

-   Payment transactions, gateway responses, and ledger entries are mock
    in-memory data.
-   No persistent database integration is currently included.
-   Duplicate-payment detection has not been implemented.
-   The project does not initiate refunds, reversals, or other real
    payment operations.
-   Authentication and authorization are not included.
-   Human approval workflows are not included.
-   The project is not a production-ready payment platform.
-   The application relies on an external LLM provider, so model
    availability, rate limits, latency, and API errors can affect
    responses.
-   A missing-ledger-entry scenario must be handled explicitly so that
    an empty ledger is not incorrectly treated as a successfully
    balanced payment.

## Possible Future Enhancements

-   Integrate a relational database such as PostgreSQL.
-   Add automated unit and integration tests for transaction, gateway,
    ledger, and failure-classification services.
-   Add explicit handling and tests for missing or incomplete ledger
    entries.
-   Implement duplicate-payment detection using transaction references,
    amount, beneficiary, and time-window rules.
-   Add structured audit logs and investigation history.
-   Add authentication and role-based authorization.
-   Add human approval for sensitive actions.
-   Add resilient handling for LLM timeouts, rate limits, and provider
    errors.
-   Add observability with metrics and distributed tracing.
-   Add Docker support and a deployment pipeline.

------------------------------------------------------------------------

## Disclaimer

This project is intended for learning, demonstration, and portfolio
purposes. It uses mock data and should not be connected to real payment
systems or used to make real financial decisions without appropriate
security, validation, testing, auditability, and operational controls.

Released under the MIT License. See [LICENSE](LICENSE).

## Author

**Pandurang Vishnu Chate**, Java developer(Spring Boot)
GitHub: [@pvchate](https://github.com/pvchate) · LinkedIn: [pandurang-chate](https://linkedin.com/in/pandurang-chate-155596189)
