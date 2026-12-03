package com.cihancalman.bank.factory;

import com.cihancalman.bank.account.Account;
import com.cihancalman.bank.account.CheckingAccount;
import com.cihancalman.bank.account.SavingsAccount;
import com.cihancalman.bank.exception.InvalidAccountTypeException;
import com.cihancalman.bank.model.AccountType;
import com.cihancalman.bank.model.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class AccountFactoryTest {

    private final Customer owner = new Customer("C1", "Cihan Çalman");
    private AccountFactory factory;

    @BeforeEach
    void setUp() {

        factory = new AccountFactory(() -> "TEST-001");
    }

    @Test
    void createCheckingReturnsCheckingAccount() {
        Account account = factory.create(AccountType.CHECKING, owner);
        assertInstanceOf(CheckingAccount.class, account);
    }

    @Test
    void createSavingsReturnsSavingsAccount() {
        Account account = factory.create(AccountType.SAVINGS, owner);
        assertInstanceOf(SavingsAccount.class, account);
    }

    @Test
    void createdCheckingAccountHasDefaultOverdraftLimit() {
        CheckingAccount account = (CheckingAccount) factory.create(AccountType.CHECKING, owner);
        assertEquals(0, AccountFactory.DEFAULT_OVERDRAFT_LIMIT.compareTo(account.getOverdraftLimit()));
    }

    @Test
    void createdAccountGetsNumberFromGenerator() {
        Account account = factory.create(AccountType.SAVINGS, owner);
        assertEquals("TEST-001", account.getAccountNumber());
    }

    @Test
    void createdAccountBelongsToGivenOwnerAndStartsEmpty() {
        Account account = factory.create(AccountType.CHECKING, owner);
        assertEquals(owner, account.getOwner());
        assertEquals(0, BigDecimal.ZERO.compareTo(account.getBalance()));
    }

    @Test
    void createWithNullTypeThrowsInvalidAccountType() {
        assertThrows(InvalidAccountTypeException.class, () -> factory.create(null, owner));
    }
}