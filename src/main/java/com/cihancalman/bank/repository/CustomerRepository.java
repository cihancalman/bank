package com.cihancalman.bank.repository;

import com.cihancalman.bank.model.Customer;


public interface CustomerRepository {


    void save(Customer customer);


    Customer findById(String customerId);
}