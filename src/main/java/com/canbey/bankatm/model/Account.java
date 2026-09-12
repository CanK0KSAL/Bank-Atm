package com.canbey.bankatm.model;

import com.canbey.bankatm.exception.InsufficientBalanceException;
import com.canbey.bankatm.exception.ValidationException;
import com.canbey.bankatm.model.enums.AccountStatus;
import com.canbey.bankatm.model.enums.AccountType;
import com.canbey.bankatm.util.MoneyUtil;

import java.math.BigDecimal;

public class Account {

    private final String accountNumber;
    private final String customerNumber;
    private final AccountType accountType;
    private AccountStatus status;
    private BigDecimal balance;

    public Account(String accountNumber,
                   String customerNumber,
                   AccountType accountType,
                   AccountStatus status,
                   BigDecimal balance) {
        this.accountNumber = requireText(accountNumber, "Account number");
        this.customerNumber = requireText(customerNumber, "Customer number");
        this.accountType = accountType;
        this.status = status;
        this.balance = MoneyUtil.normalize(balance);
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getCustomerNumber() {
        return customerNumber;
    }

    public AccountType getAccountType() {
        return accountType;
    }

    public AccountStatus getStatus() {
        return status;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public boolean belongsTo(String customerNumber) {
        return this.customerNumber.equals(customerNumber);
    }

    public boolean isActive() {
        return status == AccountStatus.ACTIVE;
    }

    public void deposit(BigDecimal amount) {
        ensureActive();
        MoneyUtil.requirePositive(amount);
        balance = balance.add(MoneyUtil.normalize(amount));
    }

    public void withdraw(BigDecimal amount) {
        ensureActive();
        MoneyUtil.requirePositive(amount);

        BigDecimal normalizedAmount = MoneyUtil.normalize(amount);

        if (balance.compareTo(normalizedAmount) < 0) {
            throw new InsufficientBalanceException("Insufficient balance.");
        }

        balance = balance.subtract(normalizedAmount);
    }

    public void block() {
        status = AccountStatus.BLOCKED;
    }

    public void activate() {
        status = AccountStatus.ACTIVE;
    }

    public void close() {
        status = AccountStatus.CLOSED;
    }

    private void ensureActive() {
        if (status != AccountStatus.ACTIVE) {
            throw new ValidationException("Only active accounts can perform this operation.");
        }
    }

    private String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new ValidationException(fieldName + " cannot be blank.");
        }
        return value.trim();
    }
}