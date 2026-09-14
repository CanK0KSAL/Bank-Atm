package com.canbey.bankatm.service;

import com.canbey.bankatm.model.Account;
import com.canbey.bankatm.model.Transaction;
import com.canbey.bankatm.model.enums.TransactionType;
import com.canbey.bankatm.repository.TransactionRepository;
import com.canbey.bankatm.util.IdGenerator;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public void recordDeposit(Account account, BigDecimal amount) {
        save(account.getAccountNumber(), null, TransactionType.DEPOSIT, amount,
                account.getBalance(), "Cash deposit");
    }

    public void recordWithdraw(Account account, BigDecimal amount) {
        save(account.getAccountNumber(), null, TransactionType.WITHDRAW, amount,
                account.getBalance(), "Cash withdrawal");
    }

    public void recordTransferOut(Account fromAccount, Account toAccount, BigDecimal amount) {
        save(fromAccount.getAccountNumber(), toAccount.getAccountNumber(),
                TransactionType.TRANSFER_OUT, amount, fromAccount.getBalance(),
                "Transfer sent");
    }

    public void recordTransferIn(Account toAccount, Account fromAccount, BigDecimal amount) {
        save(toAccount.getAccountNumber(), fromAccount.getAccountNumber(),
                TransactionType.TRANSFER_IN, amount, toAccount.getBalance(),
                "Transfer received");
    }

    public List<Transaction> getAccountHistory(String accountNumber) {
        return transactionRepository.findByAccountNumber(accountNumber);
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    private void save(String accountNumber,
                      String relatedAccountNumber,
                      TransactionType type,
                      BigDecimal amount,
                      BigDecimal balanceAfterTransaction,
                      String description) {
        Transaction transaction = new Transaction(
                IdGenerator.generateTransactionId(),
                accountNumber,
                relatedAccountNumber,
                type,
                amount,
                balanceAfterTransaction,
                description,
                LocalDateTime.now()
        );
        transactionRepository.save(transaction);
    }
}