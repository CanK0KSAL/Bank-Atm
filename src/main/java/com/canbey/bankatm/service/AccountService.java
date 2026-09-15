package com.canbey.bankatm.service;

import com.canbey.bankatm.exception.ValidationException;
import com.canbey.bankatm.model.Account;
import com.canbey.bankatm.repository.AccountRepository;

import java.math.BigDecimal;
import java.util.List;

public class AccountService {

    private final AccountRepository accountRepository;
    private final TransactionService transactionService;

    public AccountService(AccountRepository accountRepository,
                          TransactionService transactionService) {
        this.accountRepository = accountRepository;
        this.transactionService = transactionService;
    }

    public List<Account> getAccountsForCustomer(String customerNumber) {
        return accountRepository.findByCustomerNumber(customerNumber);
    }

    public BigDecimal getBalance(String customerNumber, String accountNumber) {
        Account account = findOwnedAccount(customerNumber, accountNumber);
        return account.getBalance();
    }

    public void deposit(String customerNumber, String accountNumber, BigDecimal amount) {
        Account account = findOwnedAccount(customerNumber, accountNumber);
        account.deposit(amount);

        accountRepository.save(account);
        transactionService.recordDeposit(account, amount);
    }

    public void withdraw(String customerNumber, String accountNumber, BigDecimal amount) {
        Account account = findOwnedAccount(customerNumber, accountNumber);
        account.withdraw(amount);

        accountRepository.save(account);
        transactionService.recordWithdraw(account, amount);
    }

    private Account findOwnedAccount(String customerNumber, String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ValidationException("Account not found."));

        if (!account.belongsTo(customerNumber)) {
            throw new ValidationException("You do not own this account.");
        }

        return account;
    }
}