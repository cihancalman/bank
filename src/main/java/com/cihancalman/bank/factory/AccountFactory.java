package com.cihancalman.bank.factory;

import com.cihancalman.bank.account.Account;
import com.cihancalman.bank.account.CheckingAccount;
import com.cihancalman.bank.account.SavingsAccount;
import com.cihancalman.bank.exception.InvalidAccountTypeException;
import com.cihancalman.bank.interest.CheckingInterestPolicy;
import com.cihancalman.bank.interest.SavingsInterestPolicy;
import com.cihancalman.bank.model.AccountType;
import com.cihancalman.bank.model.Customer;

import java.math.BigDecimal;


public class AccountFactory {

    public static final BigDecimal DEFAULT_OVERDRAFT_LIMIT = new BigDecimal("1000");

    private final AccountNumberGenerator numberGenerator;

    public AccountFactory(AccountNumberGenerator numberGenerator) {
        this.numberGenerator = numberGenerator;
    }

    public Account create(AccountType type, Customer owner) {
        if (type == null) {
            throw new InvalidAccountTypeException();
        }
        String number = numberGenerator.next();
        return switch (type) {
            case CHECKING -> new CheckingAccount(number, owner, DEFAULT_OVERDRAFT_LIMIT,
                    new CheckingInterestPolicy(CheckingInterestPolicy.DEFAULT_MONTHLY_RATE));
            case SAVINGS -> new SavingsAccount(number, owner,
                    new SavingsInterestPolicy(SavingsInterestPolicy.DEFAULT_MONTHLY_RATE));
        };
    }
}