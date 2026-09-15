package com.canbey.bankatm.service;

import com.canbey.bankatm.exception.AccountLockedException;
import com.canbey.bankatm.exception.ValidationException;
import com.canbey.bankatm.model.Customer;
import com.canbey.bankatm.repository.CustomerRepository;
import com.canbey.bankatm.util.PinHasher;

public class AuthService {

    private final CustomerRepository customerRepository;

    public AuthService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public Customer login(String customerNumber, String rawPin) {
        Customer customer = customerRepository.findByCustomerNumber(customerNumber)
                .orElseThrow(() -> new ValidationException("Invalid customer number or PIN."));

        customer.verifyCanLogin();

        if (!PinHasher.matches(rawPin, customer.getPinHash())) {
            customer.registerFailedLoginAttempt();
            customerRepository.save(customer);

            if (customer.isLocked()) {
                throw new AccountLockedException("Customer locked after too many failed attempts.");
            }

            throw new ValidationException("Invalid customer number or PIN.");
        }

        customer.resetFailedLoginAttempts();
        customerRepository.save(customer);

        return customer;
    }
}