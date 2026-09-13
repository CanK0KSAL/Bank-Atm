package com.canbey.bankatm.repository.postgres;

import com.canbey.bankatm.config.DatabaseConfig;
import com.canbey.bankatm.model.Customer;
import com.canbey.bankatm.model.enums.Role;
import com.canbey.bankatm.repository.CustomerRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class PostgresCustomerRepository implements CustomerRepository {

    @Override
    public Optional<Customer> findByCustomerNumber(String customerNumber) {
        String sql = """
                SELECT customer_number, first_name, last_name, pin_hash, role,
                       failed_login_attempts, active, locked
                FROM customers
                WHERE customer_number = ?
                """;

        try (Connection connection = DriverManager.getConnection(
                DatabaseConfig.getUrl(),
                DatabaseConfig.getUsername(),
                DatabaseConfig.getPassword());
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, customerNumber);

            try (ResultSet rs = statement.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }

            return Optional.empty();
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to find customer.", ex);
        }
    }

    @Override
    public List<Customer> findAll() {
        String sql = """
                SELECT customer_number, first_name, last_name, pin_hash, role,
                       failed_login_attempts, active, locked
                FROM customers
                ORDER BY customer_number
                """;

        List<Customer> customers = new ArrayList<>();

        try (Connection connection = DriverManager.getConnection(
                DatabaseConfig.getUrl(),
                DatabaseConfig.getUsername(),
                DatabaseConfig.getPassword());
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet rs = statement.executeQuery()) {

            while (rs.next()) {
                customers.add(mapRow(rs));
            }

            return customers;
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to list customers.", ex);
        }
    }

    @Override
    public void save(Customer customer) {
        String sql = """
                INSERT INTO customers (
                    customer_number, first_name, last_name, pin_hash, role,
                    failed_login_attempts, active, locked
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT (customer_number)
                DO UPDATE SET
                    first_name = EXCLUDED.first_name,
                    last_name = EXCLUDED.last_name,
                    pin_hash = EXCLUDED.pin_hash,
                    role = EXCLUDED.role,
                    failed_login_attempts = EXCLUDED.failed_login_attempts,
                    active = EXCLUDED.active,
                    locked = EXCLUDED.locked
                """;

        try (Connection connection = DriverManager.getConnection(
                DatabaseConfig.getUrl(),
                DatabaseConfig.getUsername(),
                DatabaseConfig.getPassword());
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, customer.getCustomerNumber());
            statement.setString(2, customer.getFirstName());
            statement.setString(3, customer.getLastName());
            statement.setString(4, customer.getPinHash());
            statement.setString(5, customer.getRole().name());
            statement.setInt(6, customer.getFailedLoginAttempts());
            statement.setBoolean(7, customer.isActive());
            statement.setBoolean(8, customer.isLocked());

            statement.executeUpdate();
        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to save customer.", ex);
        }
    }

    private Customer mapRow(ResultSet rs) throws SQLException {
        return new Customer(
                rs.getString("customer_number"),
                rs.getString("first_name"),
                rs.getString("last_name"),
                rs.getString("pin_hash"),
                Role.valueOf(rs.getString("role")),
                rs.getInt("failed_login_attempts"),
                rs.getBoolean("active"),
                rs.getBoolean("locked")
        );
    }
}