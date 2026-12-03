package com.cihancalman.bank.repository;

import com.cihancalman.bank.exception.CustomerNotFoundException;
import com.cihancalman.bank.exception.DuplicateCustomerException;
import com.cihancalman.bank.model.Customer;

import java.util.HashMap;
import java.util.Map;


public class InMemoryCustomerRepository implements CustomerRepository {

    private final Map<String, Customer> customers = new HashMap<>();

    @Override
    public void save(Customer customer) {
        if (customers.containsKey(customer.getId())) {
            throw new DuplicateCustomerException(customer.getId());
        }
        customers.put(customer.getId(), customer);
    }

    @Override
    public Customer findById(String customerId) {
        Customer customer = customers.get(customerId);
        if (customer == null) {
            throw new CustomerNotFoundException(customerId);
        }
        return customer;
    }
}