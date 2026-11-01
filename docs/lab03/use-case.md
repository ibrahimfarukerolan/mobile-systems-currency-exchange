
# Lab 03 – UML Use-Case Diagram

## Project: Mobile Currency Exchange System

This diagram shows the main functions of our Currency Exchange application and how users interact with the system.

## 1. Use-Case Diagram

```mermaid
flowchart LR
    User["👤 User"]
    NBP["🏦 National Bank of Poland API"]

    subgraph System["Mobile Currency Exchange System"]
        direction TB

        UC1([Register])
        UC2([Login])
        UC3([View Exchange Rates])
        UC4([Convert Currency])
        UC5([View Wallet])
        UC6([Buy Currency])
        UC7([Sell Currency])
        UC8([View Transaction History])
        UC9([View Cached Rates])
        UC10([Check Transaction Status])
    end

    User --- UC1
    User --- UC2
    User --- UC3
    User --- UC4
    User --- UC5
    User --- UC6
    User --- UC7
    User --- UC8
    User --- UC9
    User --- UC10

    NBP --- UC3
```

## 2. Actors

### User
The user is the person who uses the mobile application.

The user can:
- Register and log in.
- View exchange rates.
- Convert currencies.
- Check wallet balances.
- Buy and sell virtual currencies.
- View transaction history.
- Check transaction status after a network problem.

### NBP API
The National Bank of Poland API provides exchange rate information.

Our backend requests the rates from the NBP API and sends them to the mobile application.

## 3. Authentication

Users must log in before accessing their wallet, buying or selling currencies, and viewing their transaction history.

The backend checks authentication before processing protected requests.

## 4. Important Rules

- Exchange rates can be displayed from the cache when offline.
- Cached rates must show their last update time.
- Buying and selling virtual currencies require an internet connection.
- The backend validates every transaction.
- The backend decides whether a transaction is successful.
- After a lost response, the mobile app checks the transaction status using its request ID.
- The same request ID must not create duplicate transactions.

## 5. Conclusion

This use-case model describes the main functions of the Currency Exchange application. It also shows the importance of authentication, exchange rate information, and safe transaction processing.
