package repository;

import model.Account;

import java.io.*;
import java.util.ArrayList;

public class AccountRepository {
    private final String fileName = "accounts.txt";

    public void saveAccounts(ArrayList<Account> accounts) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(fileName))) {
            for (Account account : accounts) {
                writer.write(account.toFileString());
                writer.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error while saving accounts: " + e.getMessage());
        }
    }

    public ArrayList<Account> loadAccounts() {
        ArrayList<Account> accounts = new ArrayList<>();
        File file = new File(fileName);

        if (!file.exists()) {
            return accounts;
        }

        try (BufferedReader reader = new BufferedReader(new FileReader(fileName))) {
            String line;

            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");

                if (parts.length == 4) {
                    String accountNumber = parts[0];
                    String pin = parts[1];
                    String ownerName = parts[2];
                    double balance = Double.parseDouble(parts[3]);

                    accounts.add(new Account(accountNumber, pin, ownerName, balance));
                }
            }
        } catch (IOException e) {
            System.out.println("Error while loading accounts: " + e.getMessage());
        }

        return accounts;
    }
}