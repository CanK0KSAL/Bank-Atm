import java.io.*;
import java.util.Scanner;

public class BankSystem {

    private Scanner scanner;
    private Account[] Accounts;
    private Account currentAccount;

    private static final String DATA_FILE = "account.txt";

    public BankSystem(){
        scanner = new Scanner(System.in);
        Accounts = new Account[4];
        initData();
    }

    private void initData(){
        File file = new File(DATA_FILE);
        if (file.exists()) {
            System.out.println("Hesaplar dosyadan yüklenmeye çalışılıyor...");
            boolean ok = loadAccountsFromFile();
            if (ok) {
                System.out.println("Hesaplar başarıyla dosyadan yüklendi.");
                return;
            } else {
                System.out.println("Dosyadan okuma başarısız oldu, varsayılan hesaplar oluşturulacak.");
            }
        } else {
            System.out.println("Veri dosyası bulunamadı, varsayılan hesaplar oluşturulacak.");
        }


        createDefaultAccounts();
        saveAccountsToFile();
    }

    private void createDefaultAccounts() {
        Accounts = new Account[4];
        Accounts[0] = new Account("Aykut", 1234, 0);
        Accounts[1] = new Account("Ayşe", 1024, 0);
        Accounts[2] = new Account("Mehmet", 1033, 0);
        Accounts[3] = new Account("Zeynep", 1014, 0);
    }

    private boolean loadAccountsFromFile(){
    try(BufferedReader reader = new BufferedReader(new FileReader(DATA_FILE))){

        Accounts = new Account[4];
        String line;
        int index= 0;

        while ((line = reader.readLine()) != null && index < Accounts.length) {
            String[] parts = line.split(";");
            if (parts.length != 3) {
                System.out.println("Geçersiz satır formatı: " + line);
                continue;
            }

            String name = parts[0].trim();
            int pin = Integer.parseInt(parts[1].trim());
            int balance = Integer.parseInt(parts[2].trim());

            Accounts[index] = new Account(name, pin, balance);
            index++;
        }

        if (index == 0) {
            System.out.println("Dosyada hiç hesap yok.");
            return false;
        }

        return true;

        } catch (IOException e) {
        System.out.println("Dosya okuma hatası: " + e.getMessage());
        return false;
        } catch (NumberFormatException e) {
        System.out.println("Dosyada sayı formatı hatası: " + e.getMessage());
        return false;
        }

    }

    private void saveAccountsToFile(){
        try (PrintWriter writer = new PrintWriter(new FileWriter(DATA_FILE))) {

            for (Account acc : Accounts) {
                if (acc == null) continue;
                writer.println(
                        acc.getCostumerName() + ";" +
                                acc.getPassword() + ";" +
                                acc.getBalance()
                );
            }


        } catch (IOException e) {
            System.out.println("Dosyaya yazma hatası: " + e.getMessage());
        }
    }
    public void run() {
        System.out.println("\n===== Bankamıza Hoşgeldiniz =====");
        AccountLogin();
    }

    // ==== Login ====
    private void AccountLogin() {
        System.out.println("\n--- Hesap Girişi ---");

        System.out.print("Hesap adı: ");
        String name = scanner.nextLine();

        System.out.print("Hesap Şifresi (PIN): ");
        String pinStr = scanner.nextLine();

        int pin;
        try {
            pin = Integer.parseInt(pinStr);
        } catch (NumberFormatException e) {
            System.out.println("Şifre sadece rakamlardan oluşan bir sayı olmalı.");
            return;
        }

        Account found = null;
        for (Account acc : Accounts) {
            if (acc != null && acc.getCostumerName().equalsIgnoreCase(name)) {
                found = acc;
                break;
            }
        }

        if (found == null) {
            System.out.println("Bu isimde bir hesap bulunamadı.");
            return;
        }

        if (found.getPassword() != pin) {
            System.out.println("Şifre yanlış.");
            return;
        }

        currentAccount = found;
        System.out.println("\nHoş geldin, " + currentAccount.getCostumerName() + "!");
        showMenu();
    }


    private void showMenu() {
        while (true) {
            System.out.println("\n--- İşlem Menüsü ---");
            System.out.println("1) Bakiye Gör");
            System.out.println("2) Para Yatır");
            System.out.println("3) Çıkış");
            System.out.print("Seçiminiz: ");

            String choiceStr = scanner.nextLine();
            int choice;

            try {
                choice = Integer.parseInt(choiceStr);
            } catch (NumberFormatException e) {
                System.out.println("Lütfen geçerli bir sayı girin.");
                continue;
            }

            switch (choice) {
                case 1:
                    showBalance();
                    break;
                case 2:
                    depositMoney();
                    break;
                case 3:
                    System.out.println("Hesaptan çıkış yapılıyor. Görüşürüz "
                            + currentAccount.getCostumerName() + "!");
                    return;
                default:
                    System.out.println("Geçersiz seçim, tekrar deneyin.");
            }
        }
    }


    private void showBalance() {
        System.out.println("\nMevcut bakiyeniz: " + currentAccount.getBalance());
    }

    // ==== Para Yatır ====
    private void depositMoney() {
        System.out.print("\nYatırmak istediğiniz tutar: ");
        String amountStr = scanner.nextLine();

        int amount;
        try {
            amount = Integer.parseInt(amountStr);
        } catch (NumberFormatException e) {
            System.out.println("Lütfen geçerli bir sayı girin.");
            return;
        }

        if (amount <= 0) {
            System.out.println("0 veya negatif tutar yatırılamaz.");
            return;
        }

        currentAccount.deposit(amount);

        saveAccountsToFile();

        System.out.println("İşlem başarılı. Yeni bakiyeniz: " + currentAccount.getBalance());
    }
}
























