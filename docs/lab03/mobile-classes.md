
# Lab 03 – Mobile Class Diagram

## Project: Mobile Currency Exchange System

This diagram shows the main classes of our Android mobile application.

The mobile application will use Kotlin. It communicates with the Spring Boot backend using HTTPS.

## 1. Mobile Class Diagram

```mermaid
classDiagram
    direction TB

    class LoginScreen {
        +enterEmail()
        +enterPassword()
        +login()
    }

    class RegisterScreen {
        +enterUserDetails()
        +register()
    }

    class ExchangeRateScreen {
        +displayRates()
        +refreshRates()
        +showCachedRates()
    }

    class ConverterScreen {
        +selectCurrencies()
        +enterAmount()
        +calculateConversion()
    }

    class WalletScreen {
        +displayBalance()
        +buyCurrency()
        +sellCurrency()
    }

    class HistoryScreen {
        +displayTransactions()
        +checkTransactionStatus()
    }

    class AuthViewModel {
        +login()
        +register()
        +logout()
    }

    class ExchangeViewModel {
        +loadRates()
        +convertCurrency()
        +loadCachedRates()
    }

    class WalletViewModel {
        +loadWallet()
        +submitTransaction()
        +checkTransactionStatus()
    }

    class ApiClient {
        +getRates()
        +login()
        +register()
        +getWallet()
        +submitTransaction()
        +getTransactionStatus()
        +getHistory()
    }

    class LocalCache {
        +saveRates()
        +getCachedRates()
        +getLastUpdateTime()
    }

    class NetworkMonitor {
        +isConnected()
        +observeConnection()
    }

    LoginScreen --> AuthViewModel
    RegisterScreen --> AuthViewModel

    ExchangeRateScreen --> ExchangeViewModel
    ConverterScreen --> ExchangeViewModel

    WalletScreen --> WalletViewModel
    HistoryScreen --> WalletViewModel

    AuthViewModel --> ApiClient
    ExchangeViewModel --> ApiClient
    WalletViewModel --> ApiClient

    ExchangeViewModel --> LocalCache
    ExchangeViewModel --> NetworkMonitor
    WalletViewModel --> NetworkMonitor
```

## 2. Main Class Responsibilities

### LoginScreen and RegisterScreen
These screens allow users to create an account and log in.

They send user input to AuthViewModel.

### ExchangeRateScreen
This screen displays exchange rates received from the backend.

When the internet is unavailable, it can display saved rates from LocalCache.

### ConverterScreen
This screen allows users to select currencies and calculate conversions.

The calculation uses an available exchange rate and shows its date.

### WalletScreen
This screen shows the user's confirmed virtual wallet balance.

Users can buy or sell virtual currencies when connected to the server.

### HistoryScreen
This screen displays confirmed transactions and allows users to check the status of an interrupted transaction.

### AuthViewModel
This class manages login, registration and authentication state.

### ExchangeViewModel
This class manages exchange rates, conversions and cached information.

### WalletViewModel
This class manages wallet information and transaction requests.

It does not decide if a transaction succeeded. The backend is responsible for the final result.

### ApiClient
This class sends HTTPS requests to the Spring Boot backend.

The mobile application does not connect directly to PostgreSQL or the NBP API.

### LocalCache
This class stores previously received exchange rates and their update time.

Cached data can be displayed offline.

### NetworkMonitor
This class monitors network connectivity.

It helps the application show offline messages and refresh information after reconnection.

## 3. Transaction Safety

When a user buys or sells virtual currency:

1. WalletViewModel creates a unique request ID.
2. ApiClient sends the request to the backend.
3. The backend validates and processes the transaction.
4. The mobile application waits for confirmation.
5. If the response is lost, the result is marked as unknown.
6. After reconnection, the application checks the transaction status using the same request ID.
7. The wallet displays only the balance confirmed by the backend.

Offline buy and sell operations are blocked and are not queued.

## 4. Conclusion

The mobile application separates user interface, application logic, network communication and local cache.

This structure makes the application easier to develop, test and maintain.
