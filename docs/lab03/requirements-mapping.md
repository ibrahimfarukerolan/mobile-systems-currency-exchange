
# Lab 03 – Requirements Mapping

## Project: Mobile Currency Exchange System

This document connects the requirements from Lab 02 with the use cases, mobile classes and backend classes designed in Lab 03.

## 1. Functional Requirements Mapping

### FR-01 – User Registration
- **Use Case:** Register
- **Mobile:** RegisterScreen, AuthViewModel
- **Backend:** AuthController, AuthService, UserRepository
- **Expected Result:** A new user account is created with valid information.

### FR-02 – User Login
- **Use Case:** Login
- **Mobile:** LoginScreen, AuthViewModel
- **Backend:** AuthController, AuthService, AuthSecurity
- **Expected Result:** Valid users can log in and access protected features.

### FR-03 – View Exchange Rates
- **Use Case:** View Exchange Rates
- **Mobile:** ExchangeRateScreen, ExchangeViewModel, ApiClient
- **Backend:** ExchangeRateController, ExchangeRateService, NbpApiClient
- **Expected Result:** The user sees exchange rates with their effective date.

### FR-04 – Convert Currency
- **Use Case:** Convert Currency
- **Mobile:** ConverterScreen, ExchangeViewModel
- **Backend:** ExchangeRateService
- **Expected Result:** The application calculates the converted amount using the selected rate.

### FR-05 – View Wallet
- **Use Case:** View Wallet
- **Mobile:** WalletScreen, WalletViewModel
- **Backend:** WalletController, WalletService, WalletRepository
- **Expected Result:** The user sees their confirmed virtual wallet balance.

### FR-06 – Buy and Sell Currency
- **Use Cases:** Buy Currency, Sell Currency
- **Mobile:** WalletScreen, WalletViewModel, ApiClient
- **Backend:** WalletController, WalletService, TransactionRepository
- **Expected Result:** Valid transactions update the wallet exactly once.

### FR-07 – Transaction History
- **Use Case:** View Transaction History
- **Mobile:** HistoryScreen, WalletViewModel
- **Backend:** TransactionController, TransactionService, TransactionRepository
- **Expected Result:** The user sees their confirmed transaction records.

### FR-08 – Cached Exchange Rates
- **Use Case:** View Cached Rates
- **Mobile:** ExchangeRateScreen, ExchangeViewModel, LocalCache
- **Backend:** ExchangeRateService, ExchangeRateRepository
- **Expected Result:** Cached rates are displayed with a timestamp when offline.

### FR-09 – Retry Failed Requests
- **Use Case:** Check Transaction Status / View Exchange Rates
- **Mobile:** WalletViewModel, ExchangeViewModel, ApiClient, NetworkMonitor
- **Backend:** WalletService, TransactionService, ExchangeRateService
- **Expected Result:** Read requests can be retried. Transaction requests use the original request ID to avoid duplicates.

---

## 2. Non-Functional Requirements Mapping

### NFR-01 – Secure Communication
- **Components:** ApiClient, Spring Security
- **Requirement:** All mobile-backend communication uses HTTPS.
- **Test:** Verify HTTPS requests and reject insecure connections.

### NFR-02 – Performance
- **Components:** ExchangeViewModel, ExchangeRateController, ExchangeRateService
- **Requirement:** At least 95% of exchange-rate requests complete within 3 seconds under normal test conditions.
- **Test:** Measure response times for 100 requests.

### NFR-03 – Network Failure Handling
- **Components:** NetworkMonitor, ExchangeViewModel, WalletViewModel
- **Requirement:** The application handles network loss without crashing.
- **Test:** Disable connectivity during a request and verify the displayed state.

### NFR-04 – Cached Data Timestamp
- **Components:** LocalCache, ExchangeRateScreen
- **Requirement:** Cached rates include their update time.
- **Test:** Open the rate screen offline and verify the timestamp.

### NFR-05 – Duplicate Transaction Prevention
- **Components:** WalletViewModel, WalletService, TransactionRepository
- **Requirement:** Repeated requests with the same request ID cannot create duplicate transactions.
- **Test:** Submit the same request ID twice and verify only one transaction is recorded.

### NFR-06 – Authorization
- **Components:** AuthSecurity, WalletController, TransactionController
- **Requirement:** Users can access only their own wallet and transactions.
- **Test:** Attempt to access another user's wallet using a valid token.

### NFR-07 – Atomic Balance Updates
- **Components:** WalletService, WalletRepository, TransactionRepository, PostgreSQL
- **Requirement:** Wallet and transaction changes must be atomic.
- **Test:** Simulate a database failure during a transaction and verify rollback.

### NFR-08 – Reliable Transaction Recovery
- **Components:** WalletViewModel, TransactionService, TransactionRepository
- **Requirement:** Unknown transaction outcomes can be checked after reconnection.
- **Test:** Drop the confirmation response, reconnect and query the original request ID.

---

## 3. Network Scenario Mapping

### Connection Lost Before Submission
- **Mobile:** NetworkMonitor, WalletViewModel
- **Backend:** No request received
- **Result:** The transaction is blocked and the balance stays unchanged.

### Connection Lost After Submission
- **Mobile:** WalletViewModel, ApiClient
- **Backend:** WalletService, TransactionService
- **Result:** The app displays an unknown status until the backend confirms the outcome.

### Timeout or Delayed Response
- **Mobile:** ApiClient, WalletViewModel
- **Backend:** WalletService
- **Result:** The app does not assume that a timed-out transaction failed.

### Retry
- **Mobile:** WalletViewModel, ApiClient
- **Backend:** WalletService, TransactionRepository
- **Result:** Reusing the same request ID does not create a duplicate transaction.

### Cached Display
- **Mobile:** ExchangeViewModel, LocalCache
- **Backend:** ExchangeRateService
- **Result:** Saved exchange rates are displayed with their last update time.

### Reconnection
- **Mobile:** NetworkMonitor, ExchangeViewModel, WalletViewModel
- **Backend:** ExchangeRateService, TransactionService
- **Result:** The app refreshes rates and checks unresolved transaction outcomes.

### Competing Transactions
- **Mobile:** WalletViewModel
- **Backend:** WalletService, WalletRepository, TransactionRepository
- **Result:** Concurrent transactions cannot create an inconsistent or negative balance.

---

## 4. Component Responsibilities

### Android Application
The mobile application handles the user interface, local cache, connectivity state and request IDs.

It does not decide whether a buy or sell transaction succeeded.

### Spring Boot Backend
The backend handles authentication, authorization, validation and transaction processing.

It provides the authoritative result for data-changing actions.

### PostgreSQL Database
The database stores users, wallets, exchange rate cache, transaction records and request IDs.

### National Bank of Poland API
The NBP API provides exchange rate data.

It does not manage accounts or virtual transactions.

---

## 5. Example End-to-End Path

**Scenario: User buys 100 EUR**

1. The user opens WalletScreen and selects Buy Currency.
2. WalletViewModel generates a unique request ID.
3. ApiClient sends an authenticated HTTPS request.
4. Spring Security validates the authentication token.
5. WalletController forwards the request to WalletService.
6. WalletService validates the amount, rate and available balance.
7. PostgreSQL atomically updates the wallet and stores the transaction.
8. The backend returns the confirmed result.
9. WalletScreen displays the updated balance.

If the response is lost, the mobile application keeps the request ID and checks the transaction status after reconnection.

## 6. Conclusion

All major functional requirements are connected to use cases and responsible components.

The diagrams show how the mobile application, backend, database and external API work together.

The backend is responsible for authoritative transaction results, while the mobile application manages the user interface and network state.
