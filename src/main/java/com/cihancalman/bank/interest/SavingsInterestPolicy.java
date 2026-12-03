package com.cihancalman.bank.interest;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class SavingsInterestPolicy implements InterestPolicy {

    public static final BigDecimal DEFAULT_MONTHLY_RATE = new BigDecimal("0.03"); // %3

    private final BigDecimal monthlyRate;

    public SavingsInterestPolicy(BigDecimal monthlyRate) {
        this.monthlyRate = monthlyRate;
    }

    @Override
    public BigDecimal calculateMonthlyInterest(BigDecimal balance) {
        return balance.multiply(monthlyRate).setScale(2, RoundingMode.HALF_UP);
    }
}