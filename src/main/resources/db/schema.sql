CREATE TABLE IF NOT EXISTS customers (
    customer_number VARCHAR(20) PRIMARY KEY,
    first_name VARCHAR(100) NOT NULL,
    last_name VARCHAR(100) NOT NULL,
    pin_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL CHECK (role IN ('CUSTOMER', 'ADMIN')),
    failed_login_attempts INTEGER NOT NULL DEFAULT 0 CHECK (failed_login_attempts >= 0),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    locked BOOLEAN NOT NULL DEFAULT FALSE
);

CREATE TABLE IF NOT EXISTS accounts (
    account_number VARCHAR(20) PRIMARY KEY,
    customer_number VARCHAR(20) NOT NULL,
    account_type VARCHAR(20) NOT NULL CHECK (account_type IN ('CHECKING', 'SAVINGS')),
    status VARCHAR(20) NOT NULL CHECK (status IN ('ACTIVE', 'BLOCKED', 'CLOSED')),
    balance NUMERIC(19,2) NOT NULL CHECK (balance >= 0),
    CONSTRAINT fk_accounts_customer
        FOREIGN KEY (customer_number) REFERENCES customers(customer_number)
        ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS transactions (
    transaction_id VARCHAR(50) PRIMARY KEY,
    account_number VARCHAR(20) NOT NULL,
    related_account_number VARCHAR(20),
    type VARCHAR(20) NOT NULL CHECK (type IN ('DEPOSIT', 'WITHDRAW', 'TRANSFER_IN', 'TRANSFER_OUT')),
    amount NUMERIC(19,2) NOT NULL CHECK (amount > 0),
    balance_after_transaction NUMERIC(19,2) NOT NULL CHECK (balance_after_transaction >= 0),
    description VARCHAR(255),
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_transactions_account
        FOREIGN KEY (account_number) REFERENCES accounts(account_number)
        ON DELETE RESTRICT
);

CREATE INDEX IF NOT EXISTS idx_accounts_customer_number
    ON accounts(customer_number);

CREATE INDEX IF NOT EXISTS idx_transactions_account_number
    ON transactions(account_number);

CREATE INDEX IF NOT EXISTS idx_transactions_created_at
    ON transactions(created_at DESC);