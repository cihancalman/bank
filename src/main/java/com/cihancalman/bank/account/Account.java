package com.cihancalman.bank.account;

import com.cihancalman.bank.exception.AccountFrozenException;
import com.cihancalman.bank.exception.InvalidAmountException;
import com.cihancalman.bank.model.AccountStatus;
import com.cihancalman.bank.model.Customer;
import com.cihancalman.bank.model.Transaction;
import com.cihancalman.bank.model.TransactionType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.cihancalman.bank.exception.InterestAlreadyAppliedException;
import com.cihancalman.bank.interest.InterestPolicy;
import java.time.YearMonth;
public abstract class Account {

    private final String accountNumber;
    private final Customer owner;
    private BigDecimal balance = BigDecimal.ZERO;
    private AccountStatus status = AccountStatus.ACTIVE;
    private final List<Transaction> transactions = new ArrayList<>();



    private final InterestPolicy interestPolicy;
    private YearMonth lastInterestMonth;

    protected Account(String accountNumber, Customer owner, InterestPolicy interestPolicy) {
        this.accountNumber = accountNumber;
        this.owner = owner;
        this.interestPolicy = interestPolicy;
    }




    public void applyMonthlyInterest(LocalDate date) {
        ensureActive();
        YearMonth month = YearMonth.from(date);
        if (month.equals(lastInterestMonth)) {
            throw new InterestAlreadyAppliedException(accountNumber, month);
        }
        BigDecimal interest = interestPolicy.calculateMonthlyInterest(balance);
        if (interest.signum() > 0) {
            credit(interest, date, TransactionType.INTEREST);
        }
        lastInterestMonth = month;
    }


    public void deposit(BigDecimal amount, LocalDate date) {
        credit(amount, date, TransactionType.DEPOSIT);
    }

    public void receiveTransfer(BigDecimal amount, LocalDate date) {
        credit(amount, date, TransactionType.TRANSFER_IN);
    }



    public void withdraw(BigDecimal amount, LocalDate date) {
        debit(amount, date, TransactionType.WITHDRAWAL);
    }

    public void sendTransfer(BigDecimal amount, LocalDate date) {
        debit(amount, date, TransactionType.TRANSFER_OUT);
    }


    public void freeze() {
        ensureActive();
        status = AccountStatus.FROZEN;
    }

    public boolean isFrozen() {
        return status == AccountStatus.FROZEN;
    }




    private void debit(BigDecimal amount, LocalDate date, TransactionType type) {
        ensureActive();
        validateAmount(amount);
        checkWithdrawalRules(amount, date);
        balance = balance.subtract(amount);
        record(type, amount, date);
    }


    protected abstract void checkWithdrawalRules(BigDecimal amount, LocalDate date);



    private void credit(BigDecimal amount, LocalDate date, TransactionType type) {
        ensureActive();
        validateAmount(amount);
        balance = balance.add(amount);
        record(type, amount, date);
    }

    private void record(TransactionType type, BigDecimal amount, LocalDate date) {
        transactions.add(new Transaction(type, amount, date, balance));
    }

    private void ensureActive() {
        if (isFrozen()) {
            throw new AccountFrozenException(accountNumber);
        }
    }

    private static void validateAmount(BigDecimal amount) {
        if (amount == null || amount.signum() <= 0) {
            throw new InvalidAmountException(amount);
        }
    }



    public String getAccountNumber() {
        return accountNumber;
    }

    public Customer getOwner() {
        return owner;
    }

    public BigDecimal getBalance() {
        return balance;
    }


    public List<Transaction> getTransactions() {
        return List.copyOf(transactions);
    }
}