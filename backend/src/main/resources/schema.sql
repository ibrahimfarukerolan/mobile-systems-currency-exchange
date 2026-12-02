CREATE TABLE IF NOT EXISTS users (
                                     user_id UUID PRIMARY KEY,
                                     email VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
    );

CREATE TABLE IF NOT EXISTS wallets (
                                       wallet_id UUID PRIMARY KEY,
                                       user_id UUID NOT NULL UNIQUE REFERENCES users(user_id),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
    );

CREATE TABLE IF NOT EXISTS exchange_rates (
                                              rate_id UUID PRIMARY KEY,
                                              base_currency VARCHAR(3) NOT NULL,
    target_currency VARCHAR(3) NOT NULL,
    rate DECIMAL(19, 8) NOT NULL CHECK (rate > 0),
    effective_date DATE NOT NULL,
    fetched_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    UNIQUE (base_currency, target_currency, effective_date)
    );