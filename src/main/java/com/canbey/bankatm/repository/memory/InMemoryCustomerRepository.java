package com.canbey.bankatm.repository.memory;

import com.canbey.bankatm.model.Customer;
import com.canbey.bankatm.repository.CustomerRepository;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InMemoryCustomerRepository implements CustomerRepository {

    private final Map<String, Customer> customersByNumber = new LinkedHashMap<>();

    @Override
    public Optional<Customer> findByCustomerNumber(String customerNumber) {
        return Optional.ofNullable(customersByNumber.get(customerNumber));
    }

    @Override
    public List<Customer> findAll() {
        return new ArrayList<>(customersByNumber.values());
    }

    @Override
    public void save(Customer customer) {
        customersByNumber.put(customer.getCustomerNumber(), customer);
    }
}