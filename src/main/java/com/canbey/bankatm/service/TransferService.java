package com.canbey.bankatm.service;

import com.canbey.bankatm.config.DatabaseConfig;
import com.canbey.bankatm.exception.ValidationException;
import com.canbey.bankatm.model.Account;
import com.canbey.bankatm.model.enums.AccountStatus;
import com.canbey.bankatm.model.enums.AccountType;
import com.canbey.bankatm.model.enums.TransactionType;
import com.canbey.bankatm.util.IdGenerator;
import com.canbey.bankatm.util.MoneyUtil;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;

public class TransferService {

    public void transfer(String customerNumber,
                         String fromAccountNumber,
                         String toAccountNumber,
                         BigDecimal amount) {

        if (fromAccountNumber.equals(toAccountNumber)) {
            throw new ValidationException("Sender and receiver accounts must be different.");
        }

        MoneyUtil.requirePositive(amount);

        try (Connection connection = DriverManager.getConnection(
                DatabaseConfig.getUrl(),
                DatabaseConfig.getUsername(),
                DatabaseConfig.getPassword())) {

            connection.setAutoCommit(false);

            try {
                Account[] lockedAccounts = lockAccountsInStableOrder(connection, fromAccountNumber, toAccountNumber);

                Account fromAccount = fromAccountNumber.equals(lockedAccounts[0].getAccountNumber())
                        ? lockedAccounts[0]
                        : lockedAccounts[1];

                Account toAccount = toAccountNumber.equals(lockedAccounts[0].getAccountNumber())
                        ? lockedAccounts[0]
                        : lockedAccounts[1];

                if (!fromAccount.belongsTo(customerNumber)) {
                    throw new ValidationException("You do not own the sender account.");
                }

                fromAccount.withdraw(amount);
                toAccount.deposit(amount);

                updateAccount(connection, fromAccount);
                updateAccount(connection, toAccount);

                LocalDateTime now = LocalDateTime.now();

                insertTransaction(
                        connection,
                        IdGenerator.generateTransactionId(),
                        fromAccount.getAccountNumber(),
                        toAccount.getAccountNumber(),
                        TransactionType.TRANSFER_OUT,
                        amount,
                        fromAccount.getBalance(),
                        "Transfer sent",
                        now
                );

                insertTransaction(
                        connection,
                        IdGenerator.generateTransactionId(),
                        toAccount.getAccountNumber(),
                        fromAccount.getAccountNumber(),
                        TransactionType.TRANSFER_IN,
                        amount,
                        toAccount.getBalance(),
                        "Transfer received",
                        now
                );

                connection.commit();

            } catch (Exception ex) {
                connection.rollback();

                if (ex instanceof RuntimeException runtimeException) {
                    throw runtimeException;
                }

                throw new IllegalStateException("Transfer failed and was rolled back.", ex);
            } finally {
                connection.setAutoCommit(true);
            }

        } catch (SQLException ex) {
            throw new IllegalStateException("Database connection error during transfer.", ex);
        }
    }

    private Account[] lockAccountsInStableOrder(Connection connection,
                                                String fromAccountNumber,
                                                String toAccountNumber) throws SQLException {

        String firstAccountNumber = fromAccountNumber.compareTo(toAccountNumber) < 0
                ? fromAccountNumber
                : toAccountNumber;

        String secondAccountNumber = fromAccountNumber.compareTo(toAccountNumber) < 0
                ? toAccountNumber
                : fromAccountNumber;

        Account firstAccount = loadAccountForUpdate(connection, firstAccountNumber);
        Account secondAccount = loadAccountForUpdate(connection, secondAccountNumber);

        return new Account[]{firstAccount, secondAccount};
    }

    private Account loadAccountForUpdate(Connection connection, String accountNumber) throws SQLException {
        String sql = """
                SELECT account_number, customer_number, account_type, status, balance
                FROM accounts
                WHERE account_number = ?
                FOR UPDATE
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, accountNumber);

            try (ResultSet rs = statement.executeQuery()) {
                if (!rs.next()) {
                    throw new ValidationException("Account not found: " + accountNumber);
                }

                return new Account(
                        rs.getString("account_number"),
                        rs.getString("customer_number"),
                        AccountType.valueOf(rs.getString("account_type")),
                        AccountStatus.valueOf(rs.getString("status")),
                        rs.getBigDecimal("balance")
                );
            }
        }
    }

    private void updateAccount(Connection connection, Account account) throws SQLException {
        String sql = """
                UPDATE accounts
                SET status = ?, balance = ?
                WHERE account_number = ?
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, account.getStatus().name());
            statement.setBigDecimal(2, account.getBalance());
            statement.setString(3, account.getAccountNumber());

            int updatedRows = statement.executeUpdate();
            if (updatedRows != 1) {
                throw new SQLException("Failed to update account: " + account.getAccountNumber());
            }
        }
    }

    private void insertTransaction(Connection connection,
                                   String transactionId,
                                   String accountNumber,
                                   String relatedAccountNumber,
                                   TransactionType type,
                                   BigDecimal amount,
                                   BigDecimal balanceAfterTransaction,
                                   String description,
                                   LocalDateTime createdAt) throws SQLException {

        String sql = """
                INSERT INTO transactions (
                    transaction_id,
                    account_number,
                    related_account_number,
                    type,
                    amount,
                    balance_after_transaction,
                    description,
                    created_at
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setString(1, transactionId);
            statement.setString(2, accountNumber);
            statement.setString(3, relatedAccountNumber);
            statement.setString(4, type.name());
            statement.setBigDecimal(5, MoneyUtil.normalize(amount));
            statement.setBigDecimal(6, MoneyUtil.normalize(balanceAfterTransaction));
            statement.setString(7, description);
            statement.setTimestamp(8, Timestamp.valueOf(createdAt));

            int insertedRows = statement.executeUpdate();
            if (insertedRows != 1) {
                throw new SQLException("Failed to insert transaction for account: " + accountNumber);
            }
        }
    }
}