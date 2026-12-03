package com.cihancalman.bank.account;

import com.cihancalman.bank.exception.InsufficientFundsException;
import com.cihancalman.bank.interest.CheckingInterestPolicy;
import com.cihancalman.bank.model.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class CheckingAccountTest {

    private static final LocalDate DAY = LocalDate.of(2026, 12, 1);
    private CheckingAccount account;

    @BeforeEach
    void setUp() {
        Customer owner = new Customer("C1", "Cihan Çalman");
        account = new CheckingAccount("TR001", owner, new BigDecimal("500"),
                new CheckingInterestPolicy(new BigDecimal("0.001")));
        account.deposit(new BigDecimal("1000"), DAY);
    }

    private static void assertAmount(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual),
                "beklenen " + expected + ", gelen " + actual);
    }

    @Test
    void withdrawWithinBalanceDecreasesBalance() {
        account.withdraw(new BigDecimal("300"), DAY);
        assertAmount("700", account.getBalance());
    }

    @Test
    void withdrawIntoOverdraftAllowsNegativeBalance() {
        account.withdraw(new BigDecimal("1200"), DAY);
        assertAmount("-200", account.getBalance());
    }

    @Test
    void withdrawUpToExactOverdraftLimitIsAllowed() {
        account.withdraw(new BigDecimal("1500"), DAY);
        assertAmount("-500", account.getBalance());
    }

    @Test
    void withdrawBeyondOverdraftLimitThrowsInsufficientFunds() {
        assertThrows(InsufficientFundsException.class,
                () -> account.withdraw(new BigDecimal("1501"), DAY));
    }

    @Test
    void failedWithdrawDoesNotChangeBalance() {
        assertThrows(InsufficientFundsException.class,
                () -> account.withdraw(new BigDecimal("2000"), DAY));
        assertAmount("1000", account.getBalance());
    }

    @Test
    void manyWithdrawalsInSameMonthAreAllowed() {
        for (int i = 0; i < 5; i++) {
            account.withdraw(new BigDecimal("10"), DAY);
        }
        assertAmount("950", account.getBalance());
    }
}