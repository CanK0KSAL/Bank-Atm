package com.canbey.bankatm.service;

import com.canbey.bankatm.exception.ValidationException;
import com.canbey.bankatm.model.Account;
import com.canbey.bankatm.model.Customer;
import com.canbey.bankatm.model.enums.AccountStatus;
import com.canbey.bankatm.model.enums.AccountType;
import com.canbey.bankatm.model.enums.Role;
import com.canbey.bankatm.repository.AccountRepository;
import com.canbey.bankatm.repository.CustomerRepository;
import com.canbey.bankatm.util.IdGenerator;
import com.canbey.bankatm.util.MoneyUtil;
import com.canbey.bankatm.util.PinHasher;

import java.math.BigDecimal;
import java.util.List;

public class AdminService {

    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;

    public AdminService(CustomerRepository customerRepository,
                        AccountRepository accountRepository) {
        this.customerRepository = customerRepository;
        this.accountRepository = accountRepository;
    }

    public Customer createCustomer(String firstName, String lastName, String rawPin, Role role) {
        Customer customer = new Customer(
                IdGenerator.generateCustomerNumber(),
                firstName,
                lastName,
                PinHasher.hash(rawPin),
                role,
                0,
                true,
                false
        );

        customerRepository.save(customer);
        return customer;
    }

    public Account openAccount(String customerNumber, AccountType accountType, BigDecimal initialBalance) {
        customerRepository.findByCustomerNumber(customerNumber)
                .orElseThrow(() -> new ValidationException("Customer not found."));

        Account account = new Account(
                IdGenerator.generateAccountNumber(),
                customerNumber,
                accountType,
                AccountStatus.ACTIVE,
                BigDecimal.ZERO
        );

        if (initialBalance != null && initialBalance.compareTo(BigDecimal.ZERO) > 0) {
            account.deposit(MoneyUtil.normalize(initialBalance));
        }

        accountRepository.save(account);
        return account;
    }

    public void unlockCustomer(String customerNumber) {
        Customer customer = customerRepository.findByCustomerNumber(customerNumber)
                .orElseThrow(() -> new ValidationException("Customer not found."));

        customer.unlock();
        customer.activate();
        customerRepository.save(customer);
    }

    public void deactivateCustomer(String customerNumber) {
        Customer customer = customerRepository.findByCustomerNumber(customerNumber)
                .orElseThrow(() -> new ValidationException("Customer not found."));

        customer.deactivate();
        customerRepository.save(customer);
    }

    public void blockAccount(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ValidationException("Account not found."));

        account.block();
        accountRepository.save(account);
    }

    public void activateAccount(String accountNumber) {
        Account account = accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ValidationException("Account not found."));

        account.activate();
        accountRepository.save(account);
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public List<Account> getAllAccounts() {
        return accountRepository.findAll();
    }
}