package com.cihancalman.bank.repository;

import com.cihancalman.bank.account.Account;
import com.cihancalman.bank.account.SavingsAccount;
import com.cihancalman.bank.exception.AccountNotFoundException;
import com.cihancalman.bank.interest.SavingsInterestPolicy;
import com.cihancalman.bank.model.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryAccountRepositoryTest {

    private final Customer owner = new Customer("C1", "Cihan Çalman");
    private AccountRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryAccountRepository();
    }

    private Account account(String number) {
        return new SavingsAccount(number, owner, new SavingsInterestPolicy(new BigDecimal("0.03")));
    }

    @Test
    void savedAccountCanBeFoundByNumber() {
        Account account = account("TR0001");
        repository.save(account);
        assertSame(account, repository.findByNumber("TR0001"));
    }

    @Test
    void findingUnknownAccountThrowsAccountNotFound() {
        assertThrows(AccountNotFoundException.class, () -> repository.findByNumber("TR9999"));
    }

    @Test
    void findAllReturnsEverySavedAccountInInsertionOrder() {
        repository.save(account("TR0001"));
        repository.save(account("TR0002"));
        List<Account> all = repository.findAll();
        assertEquals(2, all.size());
        assertEquals("TR0001", all.get(0).getAccountNumber());
        assertEquals("TR0002", all.get(1).getAccountNumber());
    }

    @Test
    void findAllOnEmptyRepositoryReturnsEmptyList() {
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void findAllResultCannotBeModified() {
        repository.save(account("TR0001"));
        List<Account> all = repository.findAll();
        assertThrows(UnsupportedOperationException.class, () -> all.clear());
    }
}