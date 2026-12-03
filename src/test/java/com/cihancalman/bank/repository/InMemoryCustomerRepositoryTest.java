package com.cihancalman.bank.repository;

import com.cihancalman.bank.exception.CustomerNotFoundException;
import com.cihancalman.bank.exception.DuplicateCustomerException;
import com.cihancalman.bank.model.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryCustomerRepositoryTest {

    private CustomerRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryCustomerRepository();
    }

    @Test
    void savedCustomerCanBeFoundById() {
        Customer customer = new Customer("C1", "Cihan Çalman");
        repository.save(customer);
        assertSame(customer, repository.findById("C1"));
    }

    @Test
    void findingUnknownCustomerThrowsCustomerNotFound() {
        assertThrows(CustomerNotFoundException.class, () -> repository.findById("C99"));
    }

    @Test
    void savingCustomerWithExistingIdThrowsDuplicateCustomer() {
        repository.save(new Customer("C1", "Cihan Çalman"));
        assertThrows(DuplicateCustomerException.class,
                () -> repository.save(new Customer("C1", "Başka Biri")));
    }
}