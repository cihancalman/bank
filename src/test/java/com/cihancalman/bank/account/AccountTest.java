package com.cihancalman.bank.account;

import com.cihancalman.bank.exception.AccountFrozenException;
import com.cihancalman.bank.exception.InvalidAmountException;
import com.cihancalman.bank.interest.CheckingInterestPolicy;
import com.cihancalman.bank.model.Customer;
import com.cihancalman.bank.model.Transaction;
import com.cihancalman.bank.model.TransactionType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;


class AccountTest {

    private static final LocalDate DAY = LocalDate.of(2026, 12, 1);
    private Account account;

    @BeforeEach
    void setUp() {
        Customer owner = new Customer("C1", "Cihan Çalman");
        account = new CheckingAccount("TR001", owner, BigDecimal.ZERO,
                new CheckingInterestPolicy(new BigDecimal("0.001")));
    }

    private static void assertAmount(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual),
                "beklenen " + expected + ", gelen " + actual);
    }



    @Test
    void depositIncreasesBalance() {
        account.deposit(new BigDecimal("100"), DAY);
        assertAmount("100", account.getBalance());
    }

    @Test
    void depositRecordsTransactionWithBalanceAfter() {
        account.deposit(new BigDecimal("100"), DAY);
        Transaction t = account.getTransactions().get(0);
        assertEquals(TransactionType.DEPOSIT, t.type());
        assertEquals(DAY, t.date());
        assertAmount("100", t.balanceAfter());
    }

    @Test
    void depositOfZeroThrowsInvalidAmount() {
        assertThrows(InvalidAmountException.class,
                () -> account.deposit(BigDecimal.ZERO, DAY));
    }

    @Test
    void depositOfNegativeAmountThrowsInvalidAmount() {
        assertThrows(InvalidAmountException.class,
                () -> account.deposit(new BigDecimal("-5"), DAY));
    }

    @Test
    void depositOfNullAmountThrowsInvalidAmount() {
        assertThrows(InvalidAmountException.class,
                () -> account.deposit(null, DAY));
    }

    @Test
    void failedDepositDoesNotChangeBalance() {
        assertThrows(InvalidAmountException.class,
                () -> account.deposit(new BigDecimal("-5"), DAY));
        assertAmount("0", account.getBalance());
        assertTrue(account.getTransactions().isEmpty());
    }



    @Test
    void withdrawOfZeroThrowsInvalidAmount() {
        account.deposit(new BigDecimal("100"), DAY);
        assertThrows(InvalidAmountException.class,
                () -> account.withdraw(BigDecimal.ZERO, DAY));
    }



    @Test
    void receiveTransferIncreasesBalanceAndRecordsTransferIn() {
        account.receiveTransfer(new BigDecimal("50"), DAY);
        assertAmount("50", account.getBalance());
        assertEquals(TransactionType.TRANSFER_IN, account.getTransactions().get(0).type());
    }

    @Test
    void sendTransferDecreasesBalanceAndRecordsTransferOut() {
        account.deposit(new BigDecimal("100"), DAY);
        account.sendTransfer(new BigDecimal("30"), DAY);
        assertAmount("70", account.getBalance());
        assertEquals(TransactionType.TRANSFER_OUT, account.getTransactions().get(1).type());
    }



    @Test
    void freezeMarksAccountAsFrozen() {
        account.freeze();
        assertTrue(account.isFrozen());
    }

    @Test
    void freezingAlreadyFrozenAccountThrowsAccountFrozen() {
        account.freeze();
        assertThrows(AccountFrozenException.class, () -> account.freeze());
    }

    @Test
    void depositToFrozenAccountThrowsAccountFrozen() {
        account.freeze();
        assertThrows(AccountFrozenException.class,
                () -> account.deposit(new BigDecimal("10"), DAY));
    }

    @Test
    void withdrawFromFrozenAccountThrowsAccountFrozen() {
        account.deposit(new BigDecimal("100"), DAY);
        account.freeze();
        assertThrows(AccountFrozenException.class,
                () -> account.withdraw(new BigDecimal("10"), DAY));
    }



    @Test
    void transactionHistoryCannotBeModifiedFromOutside() {
        account.deposit(new BigDecimal("100"), DAY);
        List<Transaction> history = account.getTransactions();
        assertThrows(UnsupportedOperationException.class, () -> history.clear());
    }
}