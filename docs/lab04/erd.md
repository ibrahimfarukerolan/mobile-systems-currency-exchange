
# Lab 04 – Entity Relationship Diagram

## Project: Mobile Currency Exchange System

### 1. Database Overview

The application uses PostgreSQL to store user accounts, virtual wallets, currency balances, exchange rates, exchange quotes, and transactions.

The database contains six main entities.

### 2. ERD Diagram

```mermaid
erDiagram
    USERS {
        UUID user_id PK
        VARCHAR email UK
        VARCHAR password_hash
        VARCHAR full_name
        TIMESTAMP created_at
    }

    WALLETS {
        UUID wallet_id PK
        UUID user_id FK,UK
        TIMESTAMP created_at
    }

    WALLET_BALANCES {
        UUID balance_id PK
        UUID wallet_id FK
        VARCHAR currency_code
        DECIMAL amount
        TIMESTAMP updated_at
    }

    EXCHANGE_RATES {
        UUID rate_id PK
        VARCHAR base_currency
        VARCHAR target_currency
        DECIMAL rate
        DATE effective_date
        TIMESTAMP fetched_at
    }

    EXCHANGE_QUOTES {
        UUID quote_id PK
        UUID user_id FK
        UUID rate_id FK
        VARCHAR from_currency
        VARCHAR to_currency
        DECIMAL source_amount
        DECIMAL target_amount
        DECIMAL quoted_rate
        TIMESTAMP expires_at
        TIMESTAMP created_at
    }

    TRANSACTIONS {
        UUID transaction_id PK
        UUID user_id FK
        UUID wallet_id FK
        UUID quote_id FK
        UUID request_id UK
        VARCHAR transaction_type
        VARCHAR status
        DECIMAL source_amount
        DECIMAL target_amount
        TIMESTAMP created_at
    }

    USERS ||--|| WALLETS : owns
    WALLETS ||--o{ WALLET_BALANCES : contains
    USERS ||--o{ EXCHANGE_QUOTES : requests
    EXCHANGE_RATES ||--o{ EXCHANGE_QUOTES : referenced_by
    USERS ||--o{ TRANSACTIONS : performs
    WALLETS ||--o{ TRANSACTIONS : records
    EXCHANGE_QUOTES ||--o| TRANSACTIONS : used_for
```

### 3. Entity Descriptions

#### USERS
Stores registered user information.

- `user_id`: Primary key.
- `email`: Unique email address.
- `password_hash`: Securely hashed password.
- `full_name`: User's full name.
- `created_at`: Account creation time.

#### WALLETS
Stores the virtual wallet belonging to a user.

- `wallet_id`: Primary key.
- `user_id`: Foreign key referencing USERS, unique per wallet.
- `created_at`: Wallet creation time.

Each user has one wallet.

#### WALLET_BALANCES
Stores the balance of each currency in a wallet.

- `balance_id`: Primary key.
- `wallet_id`: Foreign key referencing WALLETS.
- `currency_code`: Currency code, for example PLN, EUR or USD.
- `amount`: Current virtual balance.
- `updated_at`: Last balance update time.

The combination of `wallet_id` and `currency_code` must be unique. A wallet cannot have two balance records for the same currency.

#### EXCHANGE_RATES
Stores exchange rates received from the NBP API.

- `rate_id`: Primary key.
- `base_currency`: Source currency.
- `target_currency`: Target currency.
- `rate`: Exchange rate.
- `effective_date`: Date of the rate.
- `fetched_at`: Time when the rate was received.

#### EXCHANGE_QUOTES
Stores temporary exchange offers created by the backend.

- `quote_id`: Primary key.
- `user_id`: Foreign key referencing USERS.
- `rate_id`: Foreign key referencing EXCHANGE_RATES.
- `from_currency`: Currency being exchanged.
- `to_currency`: Currency being received.
- `source_amount`: Amount to exchange.
- `target_amount`: Calculated amount to receive.
- `quoted_rate`: Rate fixed for this offer.
- `expires_at`: Time when the offer becomes invalid.
- `created_at`: Offer creation time.

The backend rejects expired quotes.

#### TRANSACTIONS
Stores currency buy and sell operations.

- `transaction_id`: Primary key.
- `user_id`: Foreign key referencing USERS.
- `wallet_id`: Foreign key referencing WALLETS.
- `quote_id`: Foreign key referencing EXCHANGE_QUOTES.
- `request_id`: Unique identifier used for duplicate protection.
- `transaction_type`: BUY or SELL.
- `status`: Transaction status, such as SUCCESS or REJECTED.
- `source_amount`: Amount deducted from the source balance.
- `target_amount`: Amount credited to the target balance.
- `created_at`: Transaction creation time.

### 4. Database Relationships

1. One user owns one wallet.
2. One wallet contains multiple currency balances.
3. One user can request multiple exchange quotes.
4. One exchange rate can be referenced by multiple quotes.
5. One user can perform multiple transactions.
6. One wallet can have multiple transactions.
7. One quote can be used for at most one transaction.

### 5. Data Integrity Rules

- Email addresses must be unique.
- Every wallet belongs to one user.
- Each wallet can have only one balance per currency.
- Currency balances cannot be negative.
- Transaction request IDs must be unique.
- A quote can be used only once.
- Expired quotes cannot be accepted.
- The backend must validate every buy and sell request.
- Wallet balance updates and transaction records must be saved atomically.

### 6. Duplicate Protection

Every data-changing request includes a unique `request_id`.

The backend checks this ID before processing a transaction.

If the request was already processed, the backend returns its stored result instead of applying the transaction again.

This prevents duplicate transactions when the mobile application retries a request.

### 7. Recovery After Connection Loss

If the mobile application loses the response after submitting a transaction:

1. The application keeps the original request ID.
2. It displays the transaction status as unknown.
3. After reconnecting, it sends a status request to the backend.
4. The backend searches the transaction record using the request ID.
5. The application displays the authoritative result.

The mobile application does not decide transaction success by itself.

### 8. Conclusion

The database supports user authentication, virtual wallets, exchange rates, exchange quotes, and transaction history.

Primary keys, foreign keys, unique constraints, and atomic updates help maintain data consistency.

The design also supports safe retries and transaction recovery after network failures.
