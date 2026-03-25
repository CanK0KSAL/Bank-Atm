package service;

import model.Account;

import java.util.ArrayList;
    public class BankService {

        private ArrayList<Account> accounts;
        public BankService(ArrayList<Account> accounts) {
            this.accounts=accounts;
        }
        public Account login(String accountNumber,String pin){
            for (Account account: accounts){
                if (account.getAccountNumber().equals(accountNumber)&&
                        account.getPin().equals(pin)){
                    return account;
                }
            }
            return null;
        }

        public void deposit(Account account, double amount){
            account.deposit(amount);
        }
        public boolean withdraw(Account account, double amount){
           return account.withdraw(amount);
        }
        public boolean transfer(Account sender, String targetAccountNumber, double amount) {
            if (amount <= 0) {
                return false;
            }

            Account receiver = findAccountByNumber(targetAccountNumber);

            if (receiver == null) {
                return false;
            }

            if (sender == receiver) {
                return false;
            }

            if (sender.withdraw(amount)) {
                receiver.deposit(amount);
                return true;
            }

            return false;
        }

        public Account findAccountByNumber(String accountNumber) {
            for (Account account : accounts) {
                if (account.getAccountNumber().equals(accountNumber)) {
                    return account;
                }
            }
            return null;
        }

        public ArrayList<Account> getAccounts() {
            return accounts;
        }
    }
