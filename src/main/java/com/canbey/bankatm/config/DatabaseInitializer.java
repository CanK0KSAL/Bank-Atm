package com.canbey.bankatm.config;

import com.canbey.bankatm.model.Account;
import com.canbey.bankatm.model.Customer;
import com.canbey.bankatm.model.enums.AccountStatus;
import com.canbey.bankatm.model.enums.AccountType;
import com.canbey.bankatm.model.enums.Role;
import com.canbey.bankatm.repository.AccountRepository;
import com.canbey.bankatm.repository.CustomerRepository;
import com.canbey.bankatm.util.PinHasher;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.stream.Collectors;

public class DatabaseInitializer {

    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;

    public DatabaseInitializer(CustomerRepository customerRepository,
                               AccountRepository accountRepository) {
        this.customerRepository = customerRepository;
        this.accountRepository = accountRepository;
    }

    public void initialize() {
        runSchema();
        seedIfEmpty();
    }

    private void runSchema() {
        String sql = readSchemaFile();

        try (Connection connection = DriverManager.getConnection(
                DatabaseConfig.getUrl(),
                DatabaseConfig.getUsername(),
                DatabaseConfig.getPassword())) {

            String[] statements = sql.split(";");
            for (String rawStatement : statements) {
                String statementSql = rawStatement.trim();
                if (statementSql.isEmpty()) {
                    continue;
                }

                try (Statement statement = connection.createStatement()) {
                    statement.execute(statementSql);
                }
            }

        } catch (SQLException ex) {
            throw new IllegalStateException("Failed to initialize PostgreSQL schema.", ex);
        }
    }

    private void seedIfEmpty() {
        if (!customerRepository.findAll().isEmpty()) {
            return;
        }

        Customer admin = new Customer(
                "CUST900001",
                "Can",
                "Admin",
                PinHasher.hash("9999"),
                Role.ADMIN,
                0,
                true,
                false
        );

        Customer customer = new Customer(
                "CUST100001",
                "Can",
                "Customer",
                PinHasher.hash("1234"),
                Role.CUSTOMER,
                0,
                true,
                false
        );

        customerRepository.save(admin);
        customerRepository.save(customer);

        accountRepository.save(new Account(
                "ACC10000001",
                customer.getCustomerNumber(),
                AccountType.CHECKING,
                AccountStatus.ACTIVE,
                new BigDecimal("2500.00")
        ));

        accountRepository.save(new Account(
                "ACC10000002",
                customer.getCustomerNumber(),
                AccountType.SAVINGS,
                AccountStatus.ACTIVE,
                new BigDecimal("8000.00")
        ));
    }

    private String readSchemaFile() {
        InputStream inputStream = getClass().getClassLoader().getResourceAsStream("db/schema.sql");

        if (inputStream == null) {
            throw new IllegalStateException("schema.sql not found in resources/db.");
        }

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            return reader.lines().collect(Collectors.joining("\n"));
        } catch (IOException ex) {
            throw new IllegalStateException("Failed to read schema.sql.", ex);
        }
    }
}