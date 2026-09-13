package com.canbey.bankatm.repository;

import com.canbey.bankatm.model.Transaction;

import java.util.List;

public interface TransactionRepository {
    void save(Transaction transaction);
    List<Transaction> findByAccountNumber(String accountNumber);
    List<Transaction> findAll();
}