package com.canbey.bankatm.repository;

import com.canbey.bankatm.model.Account;

import java.util.List;
import java.util.Optional;

public interface AccountRepository {
    Optional<Account> findByAccountNumber(String accountNumber);
    List<Account> findByCustomerNumber(String customerNumber);
    List<Account> findAll();
    void save(Account account);
}