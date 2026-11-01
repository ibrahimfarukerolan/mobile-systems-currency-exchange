
# Lab 03 – Data Flow Diagrams

## Project: Mobile Currency Exchange System

This document explains how data moves between the Android application, Spring Boot backend, PostgreSQL database and NBP API.

We show three important scenarios:
1. Reading exchange rates.
2. Buying virtual currency.
3. Checking a transaction after a network failure.

---

## 1. Normal Read – View Exchange Rates

```mermaid
sequenceDiagram
    autonumber
    actor User
    participant App as Android App
    participant API as Spring Boot
    participant DB as PostgreSQL
    participant NBP as NBP API

    User->>App: Open exchange rates
    App->>API: GET /api/rates
    API->>DB: Check cached rates
    DB-->>API: Rates and timestamp

    alt Cached rates are fresh
        API-->>App: 200 OK + rates
    else Rates need updating
        API->>NBP: HTTPS GET exchange rates
        NBP-->>API: Rates and effective date
        API->>DB: Save updated rates
        API-->>App: 200 OK + rates
    end

    App-->>User: Display rates and date
```

### Explanation

The user opens the exchange rate screen.

The Android application sends a GET request to the Spring Boot backend.

The backend checks stored rates in PostgreSQL. If the rates are too old, the backend requests new data from the NBP API.

The application displays the rates with their update date.

The NBP API is an external data source. The mobile application does not communicate with it directly.

If fresh rates are unavailable, the backend may return cached rates marked as stale.

---

## 2. Data-Changing Action – Buy Virtual Currency

```mermaid
sequenceDiagram
    autonumber
    actor User
    participant App as Android App
    participant Auth as Spring Security
    participant API as WalletController
    participant Service as WalletService
    participant DB as PostgreSQL

    User->>App: Buy 100 EUR
    App->>App: Generate unique request ID
    App->>Auth: POST /api/wallet/buy + token
    Auth->>Auth: Validate authentication

    alt Invalid authentication
        Auth-->>App: 401 Unauthorized
        App-->>User: Please log in
    else Authenticated
        Auth->>API: Forward request
        API->>Service: Process buy request
        Service->>Service: Validate amount and rate
        Service->>DB: Check request ID and balance

        alt Invalid request or insufficient balance
            DB-->>Service: Current state
            Service-->>API: Rejected
            API-->>App: Error response
            App-->>User: Show rejection
        else Valid transaction
            Service->>DB: Atomic balance update and transaction record
            DB-->>Service: Commit successful
            Service-->>API: Confirmed transaction
            API-->>App: 200 OK + transaction ID
            App-->>User: Show confirmed balance
        end
    end
```

### Explanation

The user selects a currency and enters an amount.

The mobile application creates a unique request ID and sends the buy request with an authentication token.

Spring Security checks authentication.

WalletService validates the amount, exchange rate and available balance.

PostgreSQL stores the transaction and updates the wallet balance atomically.

**The backend is the authoritative component that decides whether the transaction succeeded.**

The mobile application only displays the confirmed result.

The same request ID must not create a second transaction.

---

## 3. Interrupted Action – Lost Response and Reconnection

```mermaid
sequenceDiagram
    autonumber
    actor User
    participant App as Android App
    participant API as Spring Boot
    participant DB as PostgreSQL

    User->>App: Buy 100 EUR
    App->>App: Save request ID locally
    App->>API: POST /api/wallet/buy
    API->>DB: Validate and process transaction
    DB-->>API: Transaction committed

    Note over App,API: Network connection is lost

    API--xApp: Confirmation response lost
    App-->>User: Transaction status unknown

    Note over App: Wait for reconnection

    App->>App: Network connection restored
    App->>API: GET /api/transactions/by-request/{requestId}
    API->>DB: Find transaction for authenticated user
    DB-->>API: Confirmed transaction result
    API-->>App: Status and confirmed balance
    App-->>User: Show final transaction result
```

### Explanation

The user sends a buy request.

The backend may successfully process the transaction, but the confirmation response can be lost because of a network problem.

The mobile application must not assume that the transaction failed.

Instead, it keeps the original request ID and shows the status as unknown.

After reconnection, the application asks the backend for the transaction status.

The backend checks PostgreSQL and returns the authoritative result.

If the original request never reached the server, the status may be NOT_FOUND. The app must not interpret this alone as proof of failure while the original request could still be processing.

The user can safely retry only with the same request ID, using server-side idempotency protection.

---

## 4. Offline Strategy

Our application uses a block-offline-writes strategy.

- Users can view cached exchange rates offline.
- Cached rates display their last update time.
- Users cannot start new buy or sell transactions offline.
- Offline transactions are not queued.
- Requests already submitted before connection loss may have an unknown result.
- After reconnection, the application checks unresolved transactions with their original request IDs.
- The backend provides the final confirmed transaction state.

---

## 5. Data Ownership

**Android Application**
- Owns the current user interface state.
- Stores cached exchange rates and pending request IDs.
- Does not decide the final result of a transaction.

**Spring Boot Backend**
- Controls authentication and authorization.
- Validates transaction requests.
- Decides and reports authoritative transaction outcomes.

**PostgreSQL**
- Stores users, wallet balances and transaction records.
- Stores request IDs for duplicate prevention.
- Stores cached exchange rates.

**National Bank of Poland API**
- Provides official exchange rate data.
- Does not manage application accounts or wallet transactions.

---

## 6. Conclusion

The Currency Exchange System separates mobile user interaction, backend business logic, database storage and external exchange rate information.

Read operations can use cached data when clearly marked.

Data-changing operations require authentication, server validation and authoritative confirmation.

After network interruptions, the application checks transaction status before showing a final result.
