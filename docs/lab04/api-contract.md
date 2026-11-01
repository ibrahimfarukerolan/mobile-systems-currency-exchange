
# Lab 04 – REST API Contract

## Project: Mobile Currency Exchange System

### 1. API Overview

The mobile application communicates with the Spring Boot backend using HTTPS and JSON.

The backend handles authentication, exchange rates, virtual wallets, currency transactions, and transaction recovery.

**Base URL:** `https://api.example.com/api`

This is a placeholder URL for the design phase.

### 2. General API Rules

- All requests and responses use JSON.
- Protected endpoints require a Bearer token.
- The backend validates all data-changing requests.
- The backend is responsible for transaction success.
- Currency amounts are represented as decimal strings to avoid floating-point rounding errors.
- Every buy or sell request has a unique request ID.
- Retrying a transaction with the same request ID must not create another transaction.
- Error responses use a consistent structure.

### 3. Authentication

#### 3.1 Register User

**POST** `/auth/register`

Request:

```json
{
  "fullName": "John Doe",
  "email": "john@example.com",
  "password": "SecurePassword123!"
}
```

Response – `201 Created`:

```json
{
  "userId": "7f3b1c20-12ab-4e21-9c12-20a6d33c1001",
  "email": "john@example.com",
  "message": "Account created successfully"
}
```

#### 3.2 Login User

**POST** `/auth/login`

Request:

```json
{
  "email": "john@example.com",
  "password": "SecurePassword123!"
}
```

Response – `200 OK`:

```json
{
  "accessToken": "example-jwt-token",
  "tokenType": "Bearer",
  "expiresIn": 3600
}
```

### 4. Exchange Rates

#### 4.1 Get Latest Exchange Rates

**GET** `/rates`

Response – `200 OK`:

```json
{
  "baseCurrency": "PLN",
  "effectiveDate": "2026-10-30",
  "fetchedAt": "2026-10-30T12:00:00Z",
  "rates": [
    {
      "currency": "EUR",
      "rate": "4.2500"
    },
    {
      "currency": "USD",
      "rate": "3.9000"
    }
  ]
}
```

The rates are example values, not live NBP rates.

The backend fetches data from the NBP API and can use cached data when the external API is unavailable.

#### 4.2 Convert Currency

**POST** `/convert`

Request:

```json
{
  "fromCurrency": "PLN",
  "toCurrency": "EUR",
  "amount": "425.00"
}
```

Response – `200 OK`:

```json
{
  "fromCurrency": "PLN",
  "toCurrency": "EUR",
  "sourceAmount": "425.00",
  "convertedAmount": "100.00",
  "rate": "0.23529412",
  "effectiveDate": "2026-10-30"
}
```

Conversion is informational and does not change wallet balances.

### 5. Virtual Wallet

#### 5.1 Get Wallet Balances

**GET** `/wallet`

Authentication: Required.

Response – `200 OK`:

```json
{
  "walletId": "d59a2b12-0a11-40ad-9c33-7d281f1b1002",
  "balances": [
    {
      "currency": "PLN",
      "amount": "1000.00"
    },
    {
      "currency": "EUR",
      "amount": "100.00"
    }
  ]
}
```

The backend returns only the authenticated user's wallet.

### 6. Exchange Quotes

#### 6.1 Create Exchange Quote

**POST** `/quotes`

Authentication: Required.

Request:

```json
{
  "fromCurrency": "PLN",
  "toCurrency": "EUR",
  "sourceAmount": "425.00"
}
```

Response – `201 Created`:

```json
{
  "quoteId": "8a67d211-42ab-46b2-9130-1a5e621d1003",
  "fromCurrency": "PLN",
  "toCurrency": "EUR",
  "sourceAmount": "425.00",
  "targetAmount": "100.00",
  "rate": "0.23529412",
  "expiresAt": "2026-10-30T12:01:00Z"
}
```

The backend creates the quote and defines its expiration time.

A quote can be used for one successful transaction only.

### 7. Buy and Sell Currency

#### 7.1 Submit Exchange Transaction

**POST** `/wallet/transactions`

Authentication: Required.

Request:

```json
{
  "requestId": "f4c8c9e1-8c51-4a10-b451-69f1b8a01004",
  "quoteId": "8a67d211-42ab-46b2-9130-1a5e621d1003",
  "transactionType": "BUY"
}
```

Response – `201 Created`:

```json
{
  "transactionId": "f3f8a52a-11d2-42b1-b192-97c6e62c1005",
  "requestId": "f4c8c9e1-8c51-4a10-b451-69f1b8a01004",
  "transactionType": "BUY",
  "status": "SUCCESS",
  "sourceCurrency": "PLN",
  "targetCurrency": "EUR",
  "sourceAmount": "425.00",
  "targetAmount": "100.00"
}
```

For a sell transaction, the client sends `SELL` with a matching quote.

The backend must:

1. Authenticate the user.
2. Check whether the request ID already exists.
3. Validate the quote and its expiration time.
4. Validate the wallet balance.
5. Update both currency balances atomically.
6. Store the transaction result.
7. Return the authoritative result.

If the same request ID is submitted again with the same payload, the backend returns the original result without applying another balance update.

If the same request ID is reused with different data, the backend returns `409 Conflict`.

### 8. Transaction History

#### 8.1 Get Transaction History

**GET** `/transactions`

Authentication: Required.

Response – `200 OK`:

```json
{
  "transactions": [
    {
      "transactionId": "f3f8a52a-11d2-42b1-b192-97c6e62c1005",
      "transactionType": "BUY",
      "status": "SUCCESS",
      "sourceAmount": "425.00",
      "targetAmount": "100.00",
      "createdAt": "2026-10-30T12:00:30Z"
    }
  ]
}
```

### 9. Transaction Status Recovery

#### 9.1 Check Transaction Status by Request ID

**GET** `/transactions/by-request/{requestId}`

Authentication: Required.

Response – `200 OK`:

```json
{
  "requestId": "f4c8c9e1-8c51-4a10-b451-69f1b8a01004",
  "transactionId": "f3f8a52a-11d2-42b1-b192-97c6e62c1005",
  "status": "SUCCESS"
}
```

If no transaction is found, the backend returns `404 Not Found`.

A `404` result does not always prove that a timed-out request was never processed. The mobile application can safely retry using the original request ID.

### 10. Error Response Format

Example – `400 Bad Request`:

```json
{
  "error": "INVALID_AMOUNT",
  "message": "Amount must be greater than zero"
}
```

Example – `409 Conflict`:

```json
{
  "error": "INSUFFICIENT_BALANCE",
  "message": "Wallet balance is not enough"
}
```

Example – `409 Conflict`:

```json
{
  "error": "QUOTE_EXPIRED",
  "message": "The exchange quote has expired"
}
```

Example – `409 Conflict`:

```json
{
  "error": "REQUEST_ID_CONFLICT",
  "message": "Request ID was already used with different data"
}
```

### 11. HTTP Status Codes

| Status | Meaning |
|---|---|
| 200 OK | Request completed successfully |
| 201 Created | New resource or transaction created |
| 400 Bad Request | Invalid input |
| 401 Unauthorized | Missing or invalid authentication |
| 403 Forbidden | User cannot access the resource |
| 404 Not Found | Requested resource was not found |
| 409 Conflict | Business rule or request ID conflict |
| 500 Internal Server Error | Unexpected server error |
| 503 Service Unavailable | Required service is temporarily unavailable |

### 12. Offline and Recovery Rules

- The mobile app can show previously cached exchange rates while offline.
- Cached rates must display their last update time.
- The app must not submit new buy or sell transactions while offline.
- If the connection is lost after submission, the result is marked as unknown locally.
- The app keeps the original request ID and checks its status after reconnection.
- The backend database is the authoritative source for transaction outcomes.

### 13. Conclusion

This API contract defines the communication between the Android mobile application and the Spring Boot backend.

It supports user authentication, exchange rates, currency conversion, virtual wallets, transaction history, duplicate protection, and network failure recovery.
