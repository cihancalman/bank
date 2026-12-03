package com.cihancalman.bank.account;

import com.cihancalman.bank.exception.InsufficientFundsException;
import com.cihancalman.bank.exception.WithdrawalLimitExceededException;
import com.cihancalman.bank.interest.SavingsInterestPolicy;
import com.cihancalman.bank.model.Customer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class SavingsAccountTest {

    private static final LocalDate DEC_1 = LocalDate.of(2026, 12, 1);
    private static final LocalDate DEC_20 = LocalDate.of(2026, 12, 20);
    private static final LocalDate JAN_2 = LocalDate.of(2027, 1, 2);
    private static final BigDecimal TEN = new BigDecimal("10");

    private SavingsAccount account;

    @BeforeEach
    void setUp() {
        Customer owner = new Customer("C1", "Cihan Çalman");
        account = new SavingsAccount("TR002", owner,
                new SavingsInterestPolicy(new BigDecimal("0.03")));
        account.deposit(new BigDecimal("1000"), DEC_1);
    }

    private static void assertAmount(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual),
                "beklenen " + expected + ", gelen " + actual);
    }

    @Test
    void withdrawWithinBalanceDecreasesBalance() {
        account.withdraw(new BigDecimal("400"), DEC_1);
        assertAmount("600", account.getBalance());
    }

    @Test
    void withdrawingEntireBalanceIsAllowed() {
        account.withdraw(new BigDecimal("1000"), DEC_1);
        assertAmount("0", account.getBalance());
    }

    @Test
    void withdrawMoreThanBalanceThrowsInsufficientFunds() {
        assertThrows(InsufficientFundsException.class,
                () -> account.withdraw(new BigDecimal("1000.01"), DEC_1));
    }

    @Test
    void fourthWithdrawalInSameMonthThrowsWithdrawalLimitExceeded() {
        account.withdraw(TEN, DEC_1);
        account.withdraw(TEN, DEC_1);
        account.withdraw(TEN, DEC_20);
        assertThrows(WithdrawalLimitExceededException.class,
                () -> account.withdraw(TEN, DEC_20));
    }

    @Test
    void withdrawalLimitResetsInNextMonth() {
        account.withdraw(TEN, DEC_1);
        account.withdraw(TEN, DEC_1);
        account.withdraw(TEN, DEC_1);
        account.withdraw(TEN, JAN_2);
        assertAmount("960", account.getBalance());
    }

    @Test
    void outgoingTransfersCountTowardMonthlyLimit() {
        account.sendTransfer(TEN, DEC_1);
        account.sendTransfer(TEN, DEC_1);
        account.withdraw(TEN, DEC_1);
        assertThrows(WithdrawalLimitExceededException.class,
                () -> account.sendTransfer(TEN, DEC_1));
    }

    @Test
    void depositsDoNotCountTowardMonthlyLimit() {
        account.deposit(TEN, DEC_1);
        account.deposit(TEN, DEC_1);
        account.deposit(TEN, DEC_1);
        assertDoesNotThrow(() -> account.withdraw(TEN, DEC_1));
    }
}