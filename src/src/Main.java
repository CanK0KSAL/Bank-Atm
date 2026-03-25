import model.Account;
import repository.AccountRepository;
import service.BankService;

import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        AccountRepository repository = new AccountRepository();
        ArrayList<Account> accounts = repository.loadAccounts();

        if (accounts.isEmpty()) {
            accounts.add(new Account("1001", "1234", "Can", 1500));
            accounts.add(new Account("1002", "2222", "Ali", 2000));
            accounts.add(new Account("1003", "3333", "Veli", 3000));
            repository.saveAccounts(accounts);
        }

        BankService bankService = new BankService(accounts);

        while (true) {
            System.out.println("\n=== ATM SYSTEM ===");
            System.out.print("Enter account number: ");
            String accountNumber = scanner.nextLine();

            System.out.print("Enter PIN: ");
            String pin = scanner.nextLine();

            Account loggedInAccount = bankService.login(accountNumber, pin);

            if (loggedInAccount == null) {
                System.out.println("Invalid account number or PIN.");
                continue;
            }

            System.out.println("\nWelcome, " + loggedInAccount.getOwnerName());

            boolean loggedIn = true;
            while (loggedIn) {
                System.out.println("\n1. Show Balance");
                System.out.println("2. Deposit Money");
                System.out.println("3. Withdraw Money");
                System.out.println("4. Transfer Money");
                System.out.println("5. Logout");
                System.out.print("Choose: ");

                int choice;
                try {
                    choice = Integer.parseInt(scanner.nextLine());
                } catch (NumberFormatException e) {
                    System.out.println("Please enter a valid number.");
                    continue;
                }

                switch (choice) {
                    case 1:
                        System.out.println("Current balance: " + loggedInAccount.getBalance() + " Pln");
                        break;

                    case 2:
                        System.out.print("Enter amount to deposit: ");
                        double depositAmount = Double.parseDouble(scanner.nextLine());
                        bankService.deposit(loggedInAccount, depositAmount);
                        repository.saveAccounts(bankService.getAccounts());
                        System.out.println("Money deposited successfully.");
                        break;

                    case 3:
                        System.out.print("Enter amount to withdraw: ");
                        double withdrawAmount = Double.parseDouble(scanner.nextLine());

                        if (bankService.withdraw(loggedInAccount, withdrawAmount)) {
                            repository.saveAccounts(bankService.getAccounts());
                            System.out.println("Money withdrawn successfully.");
                        } else {
                            System.out.println("Insufficient balance or invalid amount.");
                        }
                        break;

                    case 4:
                        System.out.print("Enter target account number: ");
                        String targetAccount = scanner.nextLine();

                        System.out.print("Enter amount to transfer: ");
                        double transferAmount = Double.parseDouble(scanner.nextLine());

                        if (bankService.transfer(loggedInAccount, targetAccount, transferAmount)) {
                            repository.saveAccounts(bankService.getAccounts());
                            System.out.println("Transfer successful.");
                        } else {
                            System.out.println("Transfer failed.");
                        }
                        break;

                    case 5:
                        loggedIn = false;
                        System.out.println("Logged out.");
                        break;

                    default:
                        System.out.println("Invalid choice.");
                }
            }
        }
    }
}