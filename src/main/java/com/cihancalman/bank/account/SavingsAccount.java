package com.cihancalman.bank.account;

import com.cihancalman.bank.exception.InsufficientFundsException;
import com.cihancalman.bank.exception.WithdrawalLimitExceededException;
import com.cihancalman.bank.interest.InterestPolicy;
import com.cihancalman.bank.model.Customer;
import com.cihancalman.bank.model.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;


public class SavingsAccount extends Account {

    public static final int MONTHLY_WITHDRAWAL_LIMIT = 3;

    public SavingsAccount(String accountNumber, Customer owner, InterestPolicy interestPolicy) {
        super(accountNumber, owner, interestPolicy);
    }

    @Override
    protected void checkWithdrawalRules(BigDecimal amount, LocalDate date) {
        if (outgoingCountIn(YearMonth.from(date)) >= MONTHLY_WITHDRAWAL_LIMIT) {
            throw new WithdrawalLimitExceededException(getAccountNumber(), MONTHLY_WITHDRAWAL_LIMIT);
        }
        if (amount.compareTo(getBalance()) > 0) {
            throw new InsufficientFundsException(getAccountNumber(), amount, getBalance());
        }
    }


    private long outgoingCountIn(YearMonth month) {
        return getTransactions().stream()
                .filter(t -> t.type() == TransactionType.WITHDRAWAL
                        || t.type() == TransactionType.TRANSFER_OUT)
                .filter(t -> YearMonth.from(t.date()).equals(month))
                .count();
    }
}