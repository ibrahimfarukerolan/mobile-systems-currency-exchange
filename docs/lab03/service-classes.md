
# Lab 03 – Service Class Diagram

## Project: Mobile Currency Exchange System

This diagram shows the main backend classes of our Currency Exchange application.

The backend uses Java, Spring Boot and PostgreSQL. It also communicates with the National Bank of Poland (NBP) API.

## 1. Service Class Diagram

```mermaid
classDiagram
    direction TB

    class AuthController {
        +register()
        +login()
    }

    class ExchangeRateController {
        +getRates()
    }

    class WalletController {
        +getWallet()
        +buyCurrency()
        +sellCurrency()
        +getTransactionStatus()
    }

    class TransactionController {
        +getHistory()
    }

    class AuthService {
        +registerUser()
        +authenticateUser()
    }

    class ExchangeRateService {
        +fetchRates()
        +getLatestRates()
    }

    class WalletService {
        +getBalance()
        +validateTransaction()
        +processTransaction()
        +findTransactionByRequestId()
    }

    class TransactionService {
        +getTransactionHistory()
        +getTransactionStatus()
    }

    class AuthSecurity {
        +validateToken()
        +getAuthenticatedUser()
    }

    class UserRepository {
        +saveUser()
        +findByEmail()
    }

    class WalletRepository {
        +findWallet()
        +saveWallet()
    }

    class TransactionRepository {
        +saveTransaction()
        +findByRequestId()
        +findByUserId()
    }

    class ExchangeRateRepository {
        +saveRates()
        +getCachedRates()
    }

    class NbpApiClient {
        +fetchExchangeRates()
    }

    class PostgreSQL {
        Database
    }

    class NBP_API {
        ExternalDataSource
    }

    AuthController --> AuthService
    AuthService --> UserRepository

    ExchangeRateController --> ExchangeRateService
    ExchangeRateService --> ExchangeRateRepository
    ExchangeRateService --> NbpApiClient

    WalletController --> WalletService
    WalletService --> WalletRepository
    WalletService --> TransactionRepository

    TransactionController --> TransactionService
    TransactionService --> TransactionRepository
    TransactionService --> WalletRepository

    WalletService --> ExchangeRateService

    AuthSecurity ..> WalletController : protects
    AuthSecurity ..> TransactionController : protects

    UserRepository --> PostgreSQL
    WalletRepository --> PostgreSQL
    TransactionRepository --> PostgreSQL
    ExchangeRateRepository --> PostgreSQL

    NbpApiClient --> NBP_API
```

## 2. Main Responsibilities

### Controllers

Controllers receive HTTPS requests from the Android application.

- AuthController handles registration and login.
- ExchangeRateController handles exchange rate requests.
- WalletController handles wallet operations and virtual currency transactions.
- TransactionController provides transaction history.

### Services

Services contain the main business logic.

- AuthService checks user credentials and creates accounts.
- ExchangeRateService retrieves and manages exchange rates.
- WalletService validates and processes virtual currency transactions.
- TransactionService provides transaction history and transaction status.

### Security

AuthSecurity validates authentication tokens.

Protected requests must have a valid token before the backend processes them.

Users can only access their own wallets and transaction history.

### Repositories

Repositories communicate with PostgreSQL.

They store users, wallets, transactions and cached exchange rates.

### External Data Source

NbpApiClient communicates with the National Bank of Poland API.

The NBP API provides exchange rate data. It does not manage users or wallets.

## 3. Transaction Validation

Before processing a buy or sell operation, WalletService checks:

1. The user is authenticated.
2. The requested currency is supported.
3. The amount is greater than zero.
4. The user has enough virtual balance.
5. The exchange rate is valid and fresh enough.
6. The request ID has not already been processed.

If the same request ID was already processed, the backend returns its stored result instead of creating another transaction.

The wallet balance update and transaction record must be saved in one atomic database transaction.

Concurrent requests must be controlled using database locking or another safe concurrency method.

## 4. Authoritative Transaction Result

The backend is responsible for deciding whether a virtual buy or sell transaction succeeded.

The mobile application cannot assume success just because the user pressed the button.

If the mobile connection is lost after submitting a transaction:

1. The mobile application keeps the original request ID.
2. The backend may complete the transaction.
3. The mobile application shows the result as unknown.
4. After reconnection, the application requests the transaction status.
5. TransactionService checks the stored result in PostgreSQL.
6. The backend returns the confirmed status.
7. The mobile application updates the wallet display.

The backend must return the transaction result only for the authenticated owner of the request.

## 5. Conclusion

The backend separates controllers, services, repositories and external API communication.

Authentication, validation and database transactions are handled on the server.

This structure helps prevent duplicate transactions, incorrect wallet balances and unauthorized access.
