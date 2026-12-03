package com.cihancalman.bank.interest;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class InterestPolicyTest {

    private final InterestPolicy checking = new CheckingInterestPolicy(new BigDecimal("0.001"));
    private final InterestPolicy savings = new SavingsInterestPolicy(new BigDecimal("0.03"));

    private static void assertAmount(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual),
                "beklenen " + expected + ", gelen " + actual);
    }

    @Test
    void checkingPolicyAppliesRateToPositiveBalance() {
        assertAmount("1.00", checking.calculateMonthlyInterest(new BigDecimal("1000")));
    }

    @Test
    void checkingPolicyGivesNoInterestOnNegativeBalance() {
        assertAmount("0", checking.calculateMonthlyInterest(new BigDecimal("-200")));
    }

    @Test
    void checkingPolicyGivesNoInterestOnZeroBalance() {
        assertAmount("0", checking.calculateMonthlyInterest(BigDecimal.ZERO));
    }

    @Test
    void savingsPolicyAppliesRateToBalance() {
        assertAmount("30.00", savings.calculateMonthlyInterest(new BigDecimal("1000")));
    }

    @Test
    void interestIsRoundedToTwoDecimalsHalfUp() {
        // 333.50 * 0.03 = 10.005 → 10.01
        assertAmount("10.01", savings.calculateMonthlyInterest(new BigDecimal("333.50")));
    }

    @Test
    void sameBalanceGetsDifferentInterestUnderDifferentPolicies() {
        BigDecimal balance = new BigDecimal("1000");
        assertNotEquals(
                checking.calculateMonthlyInterest(balance),
                savings.calculateMonthlyInterest(balance));
    }
}