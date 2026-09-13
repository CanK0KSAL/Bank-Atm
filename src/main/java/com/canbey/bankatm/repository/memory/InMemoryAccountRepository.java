package com.canbey.bankatm.repository.memory;

import com.canbey.bankatm.model.Account;
import com.canbey.bankatm.repository.AccountRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryAccountRepository implements AccountRepository {

    private final Map<String, Account> accountsByNumber = new LinkedHashMap<>();

    @Override
    public Optional<Account> findByAccountNumber(String accountNumber) {
        return Optional.ofNullable(accountsByNumber.get(accountNumber));
    }

    @Override
    public List<Account> findByCustomerNumber(String customerNumber) {
        List<Account> result = new ArrayList<>();

        for (Account account : accountsByNumber.values()) {
            if (account.belongsTo(customerNumber)) {
                result.add(account);
            }
        }

        return result;
    }

    @Override
    public List<Account> findAll() {
        return new ArrayList<>(accountsByNumber.values());
    }

    @Override
    public void save(Account account) {
        accountsByNumber.put(account.getAccountNumber(), account);
    }
}