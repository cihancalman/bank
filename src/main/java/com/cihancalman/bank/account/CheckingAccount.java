package com.cihancalman.bank.account;

import com.cihancalman.bank.exception.InsufficientFundsException;
import com.cihancalman.bank.model.Customer;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.cihancalman.bank.interest.InterestPolicy;

public class CheckingAccount extends Account {

    private final BigDecimal overdraftLimit;

    public CheckingAccount(String accountNumber, Customer owner,
                           BigDecimal overdraftLimit, InterestPolicy interestPolicy) {
        super(accountNumber, owner, interestPolicy);
        this.overdraftLimit = overdraftLimit;
    }

    @Override
    protected void checkWithdrawalRules(BigDecimal amount, LocalDate date) {
        BigDecimal available = getBalance().add(overdraftLimit);
        if (amount.compareTo(available) > 0) {
            throw new InsufficientFundsException(getAccountNumber(), amount, available);
        }
    }

    public BigDecimal getOverdraftLimit() {
        return overdraftLimit;
    }
}