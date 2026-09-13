package com.canbey.bankatm.repository.memory;

import com.canbey.bankatm.model.Transaction;
import com.canbey.bankatm.repository.TransactionRepository;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class InMemoryTransactionRepository implements TransactionRepository {

    private final List<Transaction> transactions = new ArrayList<>();

    @Override
    public void save(Transaction transaction) {
        transactions.add(transaction);
    }

    @Override
    public List<Transaction> findByAccountNumber(String accountNumber) {
        List<Transaction> result = new ArrayList<>();

        for (Transaction transaction : transactions) {
            if (transaction.getAccountNumber().equals(accountNumber)) {
                result.add(transaction);
            }
        }

        result.sort(Comparator.comparing(Transaction::getTimestamp).reversed());
        return result;
    }

    @Override
    public List<Transaction> findAll() {
        List<Transaction> copy = new ArrayList<>(transactions);
        copy.sort(Comparator.comparing(Transaction::getTimestamp).reversed());
        return copy;
    }
}