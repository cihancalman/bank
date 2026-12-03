package com.cihancalman.bank.interest;

import java.math.BigDecimal;


public interface InterestPolicy {

    BigDecimal calculateMonthlyInterest(BigDecimal balance);
}