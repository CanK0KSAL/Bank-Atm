package com.canbey.bankatm.repository.postgres;

import com.canbey.bankatm.config.DatabaseConfig;
import com.canbey.bankatm.model.Transaction;
import com.canbey.bankatm.model.enums.TransactionType;
import com.canbey.bankatm.repository.TransactionRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PostgresTransactionRepository implements TransactionRepository {

    @Override
    public void save(Transaction transaction) {
        String sql = """
                INSERT INTO transactions (
                    transaction_id, account_number, related_account_number,
                    type, amount, balance_after_transaction, description, created_at
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DriverManager.getConnection(
                DatabaseConfig.getUrl(),
                DatabaseConfig.getUsername(),
                DatabaseConfig.getPassword());
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, transaction.getTransactionId());
            statement.setString(2, transaction.getAccountNumber());
            statement.setString(3, transaction.getRelatedAccountNumber());
            statement.setString(4, transaction.getType().name());
            statement.setBigDecimal(5, transaction.getAmount());
            statement.setBigDecimal(6, transaction.getBalanceAfterTransaction());
            statement.setString(7, transaction.getDescription());
            statement.setTimestamp(8, Timestamp.valueOf(transaction.getTimestamp()));

            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to save transaction.", ex);
        }
    }

    @Override
    public List<Transaction> findByAccountNumber(String accountNumber) {
        String sql = """
                SELECT transaction_id, account_number, related_account_number,
                       type, amount, balance_after_transaction, description, created_at
                FROM transactions
                WHERE account_number = ?
                ORDER BY created_at DESC
                """;

        List<Transaction> transactions = new ArrayList<>();

        try (Connection connection = DriverManager.getConnection(
                DatabaseConfig.getUrl(),
                DatabaseConfig.getUsername(),
                DatabaseConfig.getPassword());
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, accountNumber);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapRow(rs));
                }
            }

            return transactions;
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to list transactions for account.", ex);
        }
    }

    @Override
    public List<Transaction> findAll() {
        String sql = """
                SELECT transaction_id, account_number, related_account_number,
                       type, amount, balance_after_transaction, description, created_at
                FROM transactions
                ORDER BY created_at DESC
                """;

        List<Transaction> transactions = new ArrayList<>();

        try (Connection connection = DriverManager.getConnection(
                DatabaseConfig.getUrl(),
                DatabaseConfig.getUsername(),
                DatabaseConfig.getPassword());
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                transactions.add(mapRow(rs));
            }

            return transactions;
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to list all transactions.", ex);
        }
    }

    private Transaction mapRow(ResultSet rs) throws SQLException {
        return new Transaction(
                rs.getString("transaction_id"),
                rs.getString("account_number"),
                rs.getString("related_account_number"),
                TransactionType.valueOf(rs.getString("type")),
                rs.getBigDecimal("amount"),
                rs.getBigDecimal("balance_after_transaction"),
                rs.getString("description"),
                rs.getTimestamp("created_at").toLocalDateTime()
        );
    }
}