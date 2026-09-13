package com.canbey.bankatm.repository.postgres;

import com.canbey.bankatm.config.DatabaseConfig;
import com.canbey.bankatm.model.Account;
import com.canbey.bankatm.model.enums.AccountStatus;
import com.canbey.bankatm.model.enums.AccountType;
import com.canbey.bankatm.repository.AccountRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PostgresAccountRepository implements AccountRepository {

    @Override
    public Optional<Account> findByAccountNumber(String accountNumber) {
        String sql = """
                SELECT account_number, customer_number, account_type, status, balance
                FROM accounts
                WHERE account_number = ?
                """;

        try (Connection connection = DriverManager.getConnection(
                DatabaseConfig.getUrl(),
                DatabaseConfig.getUsername(),
                DatabaseConfig.getPassword());
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, accountNumber);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }

            return Optional.empty();
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to find account.", ex);
        }
    }

    @Override
    public List<Account> findByCustomerNumber(String customerNumber) {
        String sql = """
                SELECT account_number, customer_number, account_type, status, balance
                FROM accounts
                WHERE customer_number = ?
                ORDER BY account_number
                """;

        List<Account> accounts = new ArrayList<>();

        try (Connection connection = DriverManager.getConnection(
                DatabaseConfig.getUrl(),
                DatabaseConfig.getUsername(),
                DatabaseConfig.getPassword());
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, customerNumber);

            try (ResultSet rs = statement.executeQuery()) {
                while (rs.next()) {
                    accounts.add(mapRow(rs));
                }
            }

            return accounts;
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to list accounts for customer.", ex);
        }
    }

    @Override
    public List<Account> findAll() {
        String sql = """
                SELECT account_number, customer_number, account_type, status, balance
                FROM accounts
                ORDER BY account_number
                """;

        List<Account> accounts = new ArrayList<>();

        try (Connection connection = DriverManager.getConnection(
                DatabaseConfig.getUrl(),
                DatabaseConfig.getUsername(),
                DatabaseConfig.getPassword());
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                accounts.add(mapRow(rs));
            }

            return accounts;
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to list accounts.", ex);
        }
    }

    @Override
    public void save(Account account) {
        String sql = """
                INSERT INTO accounts (
                    account_number, customer_number, account_type, status, balance
                )
                VALUES (?, ?, ?, ?, ?)
                ON CONFLICT (account_number)
                DO UPDATE SET
                    customer_number = EXCLUDED.customer_number,
                    account_type = EXCLUDED.account_type,
                    status = EXCLUDED.status,
                    balance = EXCLUDED.balance
                """;

        try (Connection connection = DriverManager.getConnection(
                DatabaseConfig.getUrl(),
                DatabaseConfig.getUsername(),
                DatabaseConfig.getPassword());
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, account.getAccountNumber());
            statement.setString(2, account.getCustomerNumber());
            statement.setString(3, account.getAccountType().name());
            statement.setString(4, account.getStatus().name());
            statement.setBigDecimal(5, account.getBalance());

            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to save account.", ex);
        }
    }

    private Account mapRow(ResultSet rs) throws SQLException {
        return new Account(
                rs.getString("account_number"),
                rs.getString("customer_number"),
                AccountType.valueOf(rs.getString("account_type")),
                AccountStatus.valueOf(rs.getString("status")),
                rs.getBigDecimal("balance")
        );
    }
}