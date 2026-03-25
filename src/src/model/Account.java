package model;

    public class Account {
        private String accountNumber;
        private String pin;
        private String ownerName;
        private double balance;


        public Account(String accountNumber, String pin, String ownerName, double balance){
            this.accountNumber=accountNumber;
            this.pin=pin;
            this.ownerName=ownerName;
            this.balance=balance;
        }

        public String getAccountNumber(){
            return accountNumber;
        }

        public String getPin(){
            return  pin;
        }

        public String getOwnerName(){
            return ownerName;
        }

        public  double getBalance(){
            return balance;
        }

        public void deposit(double amount){
            if (amount > 0){
                balance += amount;
            }
        }

        public boolean withdraw(double amount) {
            if (amount > 0 && balance >= amount) {
                balance -= amount;
                return true;
            }
            return false;
        }
        public String toFileString(){
            return accountNumber + "," + pin + "," + ownerName + "," + balance ;
        }

        @Override
        public String toString(){
            return "Account Number:" + accountNumber +
                    "/n Account Owner" + ownerName +
                    "/n Balance" + balance;
        }
}