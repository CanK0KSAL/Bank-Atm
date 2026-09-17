package com.canbey.bankatm.app;

import com.canbey.bankatm.config.DatabaseInitializer;
import com.canbey.bankatm.model.Customer;
import com.canbey.bankatm.repository.AccountRepository;
import com.canbey.bankatm.repository.CustomerRepository;
import com.canbey.bankatm.repository.TransactionRepository;
import com.canbey.bankatm.repository.postgres.PostgresAccountRepository;
import com.canbey.bankatm.repository.postgres.PostgresCustomerRepository;
import com.canbey.bankatm.repository.postgres.PostgresTransactionRepository;
import com.canbey.bankatm.service.AccountService;
import com.canbey.bankatm.service.AdminService;
import com.canbey.bankatm.service.AuthService;
import com.canbey.bankatm.service.TransactionService;
import com.canbey.bankatm.service.TransferService;
import com.canbey.bankatm.ui.AdminMenu;
import com.canbey.bankatm.ui.CustomerMenu;
import com.canbey.bankatm.ui.LoginMenu;

import java.util.Scanner;

public class App {

    public void start() {
        CustomerRepository customerRepository = new PostgresCustomerRepository();
        AccountRepository accountRepository = new PostgresAccountRepository();
        TransactionRepository transactionRepository = new PostgresTransactionRepository();

        DatabaseInitializer initializer = new DatabaseInitializer(customerRepository, accountRepository);
        initializer.initialize();

        TransactionService transactionService = new TransactionService(transactionRepository);
        AuthService authService = new AuthService(customerRepository);
        AccountService accountService = new AccountService(accountRepository, transactionService);
        TransferService transferService = new TransferService();
        AdminService adminService = new AdminService(customerRepository, accountRepository);

        try (Scanner scanner = new Scanner(System.in)) {
            LoginMenu loginMenu = new LoginMenu(scanner, authService);
            CustomerMenu customerMenu = new CustomerMenu(scanner, accountService, transferService, transactionService);
            AdminMenu adminMenu = new AdminMenu(scanner, adminService);

            boolean running = true;

            while (running) {
                Customer loggedInCustomer = loginMenu.show();

                if (loggedInCustomer == null) {
                    running = false;
                    continue;
                }

                if (loggedInCustomer.isAdmin()) {
                    adminMenu.show(loggedInCustomer);
                } else {
                    customerMenu.show(loggedInCustomer);
                }
            }
        }

        System.out.println("Application closed.");
    }
}