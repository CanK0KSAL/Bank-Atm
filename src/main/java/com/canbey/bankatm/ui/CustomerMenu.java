package com.canbey.bankatm.ui;

import com.canbey.bankatm.model.Account;
import com.canbey.bankatm.model.Customer;
import com.canbey.bankatm.model.Transaction;
import com.canbey.bankatm.service.AccountService;
import com.canbey.bankatm.service.TransactionService;
import com.canbey.bankatm.service.TransferService;
import com.canbey.bankatm.util.InputUtil;
import com.canbey.bankatm.util.MoneyUtil;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class CustomerMenu {

    private final Scanner scanner;
    private final AccountService accountService;
    private final TransferService transferService;
    private final TransactionService transactionService;

    public CustomerMenu(Scanner scanner,
                        AccountService accountService,
                        TransferService transferService,
                        TransactionService transactionService) {
        this.scanner = scanner;
        this.accountService = accountService;
        this.transferService = transferService;
        this.transactionService = transactionService;
    }

    public void show(Customer customer) {
        boolean running = true;

        while (running) {
            System.out.println("\n==== CUSTOMER MENU ====");
            System.out.println("1. List my accounts");
            System.out.println("2. View balance");
            System.out.println("3. Deposit");
            System.out.println("4. Withdraw");
            System.out.println("5. Transfer");
            System.out.println("6. View account history");
            System.out.println("0. Logout");

            int choice = InputUtil.readMenuChoice(scanner, "Choose: ", Arrays.asList(0, 1, 2, 3, 4, 5, 6));

            try {
                switch (choice) {
                    case 1 -> listAccounts(customer);
                    case 2 -> viewBalance(customer);
                    case 3 -> deposit(customer);
                    case 4 -> withdraw(customer);
                    case 5 -> transfer(customer);
                    case 6 -> viewHistory(customer);
                    case 0 -> running = false;
                    default -> System.out.println("Invalid choice.");
                }
            } catch (RuntimeException ex) {
                System.out.println(ex.getMessage());
            }
        }
    }

    private void listAccounts(Customer customer) {
        List<Account> accounts = accountService.getAccountsForCustomer(customer.getCustomerNumber());

        System.out.println("\nYour accounts:");
        for (Account account : accounts) {
            System.out.println("- " + account.getAccountNumber()
                    + " | " + account.getAccountType()
                    + " | " + account.getStatus()
                    + " | Balance: " + MoneyUtil.format(account.getBalance()));
        }
    }

    private void viewBalance(Customer customer) {
        String accountNumber = InputUtil.readRequiredLine(scanner, "Account number: ");
        BigDecimal balance = accountService.getBalance(customer.getCustomerNumber(), accountNumber);
        System.out.println("Current balance: " + MoneyUtil.format(balance));
    }

    private void deposit(Customer customer) {
        String accountNumber = InputUtil.readRequiredLine(scanner, "Account number: ");
        BigDecimal amount = InputUtil.readAmount(scanner, "Deposit amount: ");
        accountService.deposit(customer.getCustomerNumber(), accountNumber, amount);
        System.out.println("Deposit completed.");
    }

    private void withdraw(Customer customer) {
        String accountNumber = InputUtil.readRequiredLine(scanner, "Account number: ");
        BigDecimal amount = InputUtil.readAmount(scanner, "Withdraw amount: ");
        accountService.withdraw(customer.getCustomerNumber(), accountNumber, amount);
        System.out.println("Withdrawal completed.");
    }

    private void transfer(Customer customer) {
        String fromAccount = InputUtil.readRequiredLine(scanner, "Sender account number: ");
        String toAccount = InputUtil.readRequiredLine(scanner, "Receiver account number: ");
        BigDecimal amount = InputUtil.readAmount(scanner, "Transfer amount: ");

        transferService.transfer(customer.getCustomerNumber(), fromAccount, toAccount, amount);
        System.out.println("Transfer completed.");
    }

    private void viewHistory(Customer customer) {
        String accountNumber = InputUtil.readRequiredLine(scanner, "Account number: ");

        accountService.getBalance(customer.getCustomerNumber(), accountNumber);
        List<Transaction> transactions = transactionService.getAccountHistory(accountNumber);

        if (transactions.isEmpty()) {
            System.out.println("No transaction history found.");
            return;
        }

        System.out.println("\nTransaction history for " + accountNumber + ":");
        for (Transaction transaction : transactions) {
            System.out.println(transaction.getTimestamp()
                    + " | " + transaction.getType()
                    + " | Amount: " + MoneyUtil.format(transaction.getAmount())
                    + " | Balance after: " + MoneyUtil.format(transaction.getBalanceAfterTransaction())
                    + " | Related: " + (transaction.getRelatedAccountNumber() == null ? "-" : transaction.getRelatedAccountNumber())
                    + " | " + transaction.getDescription());
        }
    }
}