package com.cihancalman.bank.account;

import com.cihancalman.bank.exception.AccountFrozenException;
import com.cihancalman.bank.exception.InterestAlreadyAppliedException;
import com.cihancalman.bank.interest.CheckingInterestPolicy;
import com.cihancalman.bank.interest.InterestPolicy;
import com.cihancalman.bank.interest.SavingsInterestPolicy;
import com.cihancalman.bank.model.Customer;
import com.cihancalman.bank.model.Transaction;
import com.cihancalman.bank.model.TransactionType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class AccountInterestTest {

    private static final LocalDate DEC_1 = LocalDate.of(2026, 12, 1);
    private static final LocalDate DEC_31 = LocalDate.of(2026, 12, 31);
    private static final LocalDate JAN_31 = LocalDate.of(2027, 1, 31);
    private static final Customer OWNER = new Customer("C1", "Cihan Çalman");

    private static void assertAmount(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual),
                "beklenen " + expected + ", gelen " + actual);
    }

    private static SavingsAccount savingsWith(String balance) {
        SavingsAccount a = new SavingsAccount("TR002", OWNER,
                new SavingsInterestPolicy(new BigDecimal("0.03")));
        a.deposit(new BigDecimal(balance), DEC_1);
        return a;
    }

    @Test
    void monthlyInterestIncreasesSavingsBalance() {
        SavingsAccount account = savingsWith("1000");
        account.applyMonthlyInterest(DEC_31);
        assertAmount("1030", account.getBalance());
    }

    @Test
    void monthlyInterestIsRecordedAsInterestTransaction() {
        SavingsAccount account = savingsWith("1000");
        account.applyMonthlyInterest(DEC_31);
        Transaction last = account.getTransactions().get(account.getTransactions().size() - 1);
        assertEquals(TransactionType.INTEREST, last.type());
        assertEquals(DEC_31, last.date());
        assertAmount("30", last.amount());
    }

    @Test
    void applyingInterestTwiceInSameMonthThrowsInterestAlreadyApplied() {
        SavingsAccount account = savingsWith("1000");
        account.applyMonthlyInterest(DEC_1);
        assertThrows(InterestAlreadyAppliedException.class,
                () -> account.applyMonthlyInterest(DEC_31));
    }

    @Test
    void interestCanBeAppliedAgainInNextMonth() {
        SavingsAccount account = savingsWith("1000");
        account.applyMonthlyInterest(DEC_31);
        account.applyMonthlyInterest(JAN_31);
        assertAmount("1060.90", account.getBalance()); // 1030 + 30.90
    }

    @Test
    void checkingAccountInOverdraftGetsNoInterestTransaction() {
        CheckingAccount account = new CheckingAccount("TR001", OWNER, new BigDecimal("500"),
                new CheckingInterestPolicy(new BigDecimal("0.001")));
        account.withdraw(new BigDecimal("200"), DEC_1);
        account.applyMonthlyInterest(DEC_31);
        assertAmount("-200", account.getBalance());
        assertEquals(1, account.getTransactions().size());
    }

    @Test
    void applyingInterestToFrozenAccountThrowsAccountFrozen() {
        SavingsAccount account = savingsWith("1000");
        account.freeze();
        assertThrows(AccountFrozenException.class,
                () -> account.applyMonthlyInterest(DEC_31));
    }

    @Test
    void accountUsesWhateverPolicyIsInjected() {
        InterestPolicy fixedSeven = balance -> new BigDecimal("7");
        SavingsAccount account = new SavingsAccount("TR003", OWNER, fixedSeven);
        account.deposit(new BigDecimal("100"), DEC_1);
        account.applyMonthlyInterest(DEC_31);
        assertAmount("107", account.getBalance());
    }
}