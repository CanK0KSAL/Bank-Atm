package com.canbey.bankatm.repository;

import com.canbey.bankatm.model.Customer;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository {
    Optional<Customer> findByCustomerNumber(String customerNumber);
    List<Customer> findAll();
    void save(Customer customer);
}