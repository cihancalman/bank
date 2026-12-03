package com.cihancalman.bank.interest;

import java.math.BigDecimal;
import java.math.RoundingMode;


public class CheckingInterestPolicy implements InterestPolicy {

    public static final BigDecimal DEFAULT_MONTHLY_RATE = new BigDecimal("0.001"); // %0,1

    private final BigDecimal monthlyRate;

    public CheckingInterestPolicy(BigDecimal monthlyRate) {
        this.monthlyRate = monthlyRate;
    }

    @Override
    public BigDecimal calculateMonthlyInterest(BigDecimal balance) {
        if (balance.signum() <= 0) {
            return BigDecimal.ZERO;
        }
        return balance.multiply(monthlyRate).setScale(2, RoundingMode.HALF_UP);
    }
}