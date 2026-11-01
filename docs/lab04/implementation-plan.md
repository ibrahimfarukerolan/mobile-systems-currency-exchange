
# Lab 04 – System Architecture and Implementation Plan

## Project: Mobile Currency Exchange System

### 1. Introduction

The Mobile Currency Exchange System is a mobile application for viewing exchange rates and making simulated currency transactions.

The system uses a three-tier architecture with an Android mobile application, a Spring Boot backend, and a PostgreSQL database.

The National Bank of Poland (NBP) API is used as an external source for exchange rates.

### 2. System Architecture

```mermaid
flowchart TB
    User["User"]

    subgraph Mobile["Mobile Application - Android / Kotlin"]
        UI["UI Screens"]
        VM["ViewModels"]
        Client["API Client"]
        Cache["Local Cache"]
        Network["Network Monitor"]

        UI --> VM
        VM --> Client
        VM --> Cache
        VM --> Network
    end

    subgraph Backend["Backend - Java / Spring Boot"]
        Security["Spring Security"]
        Controllers["REST Controllers"]
        Services["Business Services"]
        Repositories["Repositories"]
        NBPClient["NBP API Client"]

        Security --> Controllers
        Controllers --> Services
        Services --> Repositories
        Services --> NBPClient
    end

    Database[("PostgreSQL Database")]
    NBP["National Bank of Poland API"]

    User --> UI
    Client -->|"HTTPS / JSON"| Security
    Repositories --> Database
    NBPClient -->|"HTTPS"| NBP
```

### 3. Technology Stack

| Layer | Technology | Purpose |
|---|---|---|
| Mobile | Kotlin / Android | Mobile user interface |
| Mobile Architecture | MVVM | Separate UI and application state |
| Backend | Java / Spring Boot | REST API and business logic |
| Security | Spring Security | Authentication and authorization |
| Database | PostgreSQL | Persistent storage |
| External Data | NBP API | Exchange rates |
| Communication | HTTPS / JSON | Mobile-backend communication |
| Documentation | Markdown / Mermaid | Editable diagrams and documentation |
| Version Control | Git / GitHub | Team collaboration |

### 4. Main Components and Responsibilities

#### 4.1 Mobile Application

The Android application provides:

- User registration and login screens.
- Exchange rate browsing.
- Currency conversion.
- Virtual wallet balances.
- Simulated buy and sell transactions.
- Transaction history.
- Offline display of cached exchange rates.
- Network status monitoring.

The mobile application does not directly modify database balances.

#### 4.2 Spring Boot Backend

The backend provides REST endpoints and manages:

- User authentication and authorization.
- Input validation.
- Exchange quote creation and expiration.
- Currency transaction processing.
- Duplicate request detection.
- Wallet balance updates.
- Transaction history.
- Transaction status recovery.

The backend decides whether a transaction succeeded.

#### 4.3 PostgreSQL Database

PostgreSQL stores:

- User accounts.
- Virtual wallets.
- Currency balances.
- Exchange rates.
- Exchange quotes.
- Transaction records.
- Unique request IDs.

Database transactions are used to keep wallet updates consistent.

#### 4.4 NBP API

The National Bank of Poland API provides exchange rate data.

The backend communicates with the external API and stores selected rates in its database.

The NBP API is not responsible for user accounts or wallet transactions.

### 5. Logical Data Flow

#### 5.1 Reading Exchange Rates

1. The user opens the exchange rate screen.
2. The mobile application sends a request to the backend.
3. The backend checks its stored exchange rates.
4. If necessary, the backend requests updated data from the NBP API.
5. The backend returns exchange rates with their effective date.
6. The mobile application displays the results.
7. The mobile application can save the data locally for offline viewing.

#### 5.2 Buying or Selling Currency

1. The user selects the currencies and amount.
2. The mobile application requests an exchange quote.
3. The backend creates a quote with an expiration time.
4. The user confirms the transaction.
5. The mobile application generates and saves a unique request ID.
6. The backend authenticates the user and validates the quote.
7. The backend checks the wallet balance.
8. PostgreSQL atomically updates balances and stores the transaction.
9. The backend returns the confirmed result.
10. The mobile application displays the updated wallet.

#### 5.3 Recovery After Connection Loss

1. The mobile application sends a transaction request.
2. The network connection is interrupted.
3. The application keeps the original request ID.
4. The application displays the transaction status as unknown.
5. After reconnection, it requests the transaction status.
6. The backend checks the transaction record.
7. The backend returns the authoritative result.
8. If necessary, the application retries using the same request ID.

### 6. Security and Data Integrity

The system follows these rules:

- Protected API endpoints require authentication.
- Users can access only their own wallet and transaction records.
- Passwords are stored as secure hashes.
- All mobile-backend communication uses HTTPS.
- The backend validates transaction amounts and quotes.
- Every transaction request uses a unique request ID.
- The database enforces uniqueness and referential integrity.
- Wallet balance updates are atomic.
- Offline currency transactions are blocked.
- Cached rates include their update time.

### 7. Project Implementation Plan

The project will be developed in stages.

| Stage | Description | Planned Period | Responsibility |
|---|---|---|---|
| 1 | Requirements analysis and network scenarios | Labs 01–02 | Both team members |
| 2 | Use cases, class diagrams and data flow | Lab 03 | Both team members |
| 3 | ERD, API contract and M1 documentation | Lab 04 | Both team members |
| 4 | Spring Boot project setup and database entities | After M1 | Backend developer |
| 5 | Android screens and MVVM structure | After M1 | Mobile developer |
| 6 | Authentication and exchange rate integration | Implementation phase | Both team members |
| 7 | Virtual wallet and currency transactions | Implementation phase | Both team members |
| 8 | Offline caching and network recovery | Implementation phase | Both team members |
| 9 | Integration testing and bug fixing | Testing phase | Both team members |
| 10 | Final documentation and demonstration | Final phase | Both team members |

The exact calendar dates will be confirmed using the course schedule.

### 8. Team Collaboration

The project is developed by two team members using one shared GitHub repository.

Both members contribute to the same codebase.

The team uses Git commits to record changes and GitHub to share documentation and source code.

Before making changes, each member updates the local repository.

After completing a task, the member commits and pushes the changes.

### 9. Testing Strategy

The following tests are planned:

- Registration with valid and invalid information.
- Login with correct and incorrect credentials.
- Exchange rate retrieval from the backend.
- Currency conversion calculation.
- Wallet balance retrieval.
- Successful currency purchase.
- Rejected purchase with insufficient balance.
- Expired exchange quote rejection.
- Duplicate request ID handling.
- Concurrent transaction processing.
- Network interruption before submission.
- Lost response after successful transaction.
- Transaction status recovery after reconnection.
- Offline display of cached exchange rates.
- Authorization checks for wallet and transaction history.

### 10. Possible Extensions

Future versions may include:

- Exchange rate charts and historical trends.
- Currency price alerts.
- More currencies and user preferences.
- Biometric authentication.
- Push notifications.
- Detailed wallet analytics.
- Exporting transaction history.
- Improved offline experience.

These features are not required for the first implementation.

### 11. Sources

1. National Bank of Poland API Documentation: https://api.nbp.pl/
2. Android Developers Documentation: https://developer.android.com/
3. Kotlin Documentation: https://kotlinlang.org/docs/home.html
4. Spring Boot Documentation: https://docs.spring.io/spring-boot/
5. Spring Security Documentation: https://docs.spring.io/spring-security/reference/
6. PostgreSQL Documentation: https://www.postgresql.org/docs/
7. Mermaid Documentation: https://mermaid.js.org/
8. Git Documentation: https://git-scm.com/doc

### 12. Conclusion

The proposed architecture separates the mobile application, backend, database, and external exchange rate provider.

This separation makes the system easier to develop, test, and maintain.

The implementation plan describes the main development stages, team responsibilities, and testing activities.

The design also supports safe transactions, duplicate protection, and recovery from network failures.
