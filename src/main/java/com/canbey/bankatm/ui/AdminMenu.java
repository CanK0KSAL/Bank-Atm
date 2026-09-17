package com.canbey.bankatm.ui;

import com.canbey.bankatm.model.Account;
import com.canbey.bankatm.model.Customer;
import com.canbey.bankatm.model.enums.AccountType;
import com.canbey.bankatm.model.enums.Role;
import com.canbey.bankatm.service.AdminService;
import com.canbey.bankatm.util.InputUtil;
import com.canbey.bankatm.util.MoneyUtil;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class AdminMenu {

    private final Scanner scanner;
    private final AdminService adminService;

    public AdminMenu(Scanner scanner, AdminService adminService) {
        this.scanner = scanner;
        this.adminService = adminService;
    }

    public void show(Customer admin) {
        boolean running = true;

        while (running) {
            System.out.println("\n==== ADMIN MENU ====");
            System.out.println("1. List customers");
            System.out.println("2. List accounts");
            System.out.println("3. Create customer");
            System.out.println("4. Open account for customer");
            System.out.println("5. Unlock customer");
            System.out.println("6. Block account");
            System.out.println("7. Activate account");
            System.out.println("0. Logout");

            int choice = InputUtil.readMenuChoice(scanner, "Choose: ", Arrays.asList(0, 1, 2, 3, 4, 5, 6, 7));

            try {
                switch (choice) {
                    case 1 -> listCustomers();
                    case 2 -> listAccounts();
                    case 3 -> createCustomer();
                    case 4 -> openAccount();
                    case 5 -> unlockCustomer();
                    case 6 -> blockAccount();
                    case 7 -> activateAccount();
                    case 0 -> running = false;
                    default -> System.out.println("Invalid choice.");
                }
            } catch (RuntimeException ex) {
                System.out.println(ex.getMessage());
            }
        }
    }

    private void listCustomers() {
        List<Customer> customers = adminService.getAllCustomers();

        for (Customer customer : customers) {
            System.out.println(customer.getCustomerNumber()
                    + " | " + customer.getFullName()
                    + " | Role: " + customer.getRole()
                    + " | Active: " + customer.isActive()
                    + " | Locked: " + customer.isLocked()
                    + " | Failed logins: " + customer.getFailedLoginAttempts());
        }
    }

    private void listAccounts() {
        List<Account> accounts = adminService.getAllAccounts();

        for (Account account : accounts) {
            System.out.println(account.getAccountNumber()
                    + " | Customer: " + account.getCustomerNumber()
                    + " | Type: " + account.getAccountType()
                    + " | Status: " + account.getStatus()
                    + " | Balance: " + MoneyUtil.format(account.getBalance()));
        }
    }

    private void createCustomer() {
        String firstName = InputUtil.readRequiredLine(scanner, "First name: ");
        String lastName = InputUtil.readRequiredLine(scanner, "Last name: ");
        String pin = InputUtil.readRequiredLine(scanner, "PIN (4 digits): ");
        int roleChoice = InputUtil.readMenuChoice(scanner, "Role (1 = CUSTOMER, 2 = ADMIN): ", Arrays.asList(1, 2));

        Role role = roleChoice == 1 ? Role.CUSTOMER : Role.ADMIN;
        Customer customer = adminService.createCustomer(firstName, lastName, pin, role);

        System.out.println("Customer created: " + customer.getCustomerNumber());
    }

    private void openAccount() {
        String customerNumber = InputUtil.readRequiredLine(scanner, "Customer number: ");
        int accountTypeChoice = InputUtil.readMenuChoice(scanner, "Account type (1 = CHECKING, 2 = SAVINGS): ", Arrays.asList(1, 2));
        BigDecimal initialBalance = InputUtil.readAmount(scanner, "Initial balance: ");

        AccountType accountType = accountTypeChoice == 1 ? AccountType.CHECKING : AccountType.SAVINGS;
        Account account = adminService.openAccount(customerNumber, accountType, initialBalance);

        System.out.println("Account created: " + account.getAccountNumber());
    }

    private void unlockCustomer() {
        String customerNumber = InputUtil.readRequiredLine(scanner, "Customer number: ");
        adminService.unlockCustomer(customerNumber);
        System.out.println("Customer unlocked.");
    }

    private void blockAccount() {
        String accountNumber = InputUtil.readRequiredLine(scanner, "Account number: ");
        adminService.blockAccount(accountNumber);
        System.out.println("Account blocked.");
    }

    private void activateAccount() {
        String accountNumber = InputUtil.readRequiredLine(scanner, "Account number: ");
        adminService.activateAccount(accountNumber);
        System.out.println("Account activated.");
    }
}