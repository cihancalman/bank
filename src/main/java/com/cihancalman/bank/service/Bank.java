package com.cihancalman.bank.service;

import com.cihancalman.bank.account.Account;
import com.cihancalman.bank.exception.AccountFrozenException;
import com.cihancalman.bank.exception.SameAccountTransferException;
import com.cihancalman.bank.factory.AccountFactory;
import com.cihancalman.bank.model.AccountType;
import com.cihancalman.bank.model.Customer;
import com.cihancalman.bank.model.Transaction;
import com.cihancalman.bank.repository.AccountRepository;
import com.cihancalman.bank.repository.CustomerRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;


public class Bank {

    private final CustomerRepository customers;
    private final AccountRepository accounts;
    private final AccountFactory accountFactory;

    public Bank(CustomerRepository customers, AccountRepository accounts, AccountFactory accountFactory) {
        this.customers = customers;
        this.accounts = accounts;
        this.accountFactory = accountFactory;
    }



    public Customer registerCustomer(String customerId, String fullName) {
        Customer customer = new Customer(customerId, fullName);
        customers.save(customer);
        return customer;
    }

    public Account openAccount(String customerId, AccountType type) {
        Customer owner = customers.findById(customerId);
        Account account = accountFactory.create(type, owner);
        accounts.save(account);
        return account;
    }



    public void deposit(String accountNumber, BigDecimal amount, LocalDate date) {
        accounts.findByNumber(accountNumber).deposit(amount, date);
    }

    public void withdraw(String accountNumber, BigDecimal amount, LocalDate date) {
        accounts.findByNumber(accountNumber).withdraw(amount, date);
    }


    public void transfer(String fromNumber, String toNumber, BigDecimal amount, LocalDate date) {
        if (fromNumber.equals(toNumber)) {
            throw new SameAccountTransferException(fromNumber);
        }
        Account from = accounts.findByNumber(fromNumber);
        Account to = accounts.findByNumber(toNumber);
        if (to.isFrozen()) {
            throw new AccountFrozenException(toNumber);
        }
        from.sendTransfer(amount, date);
        to.receiveTransfer(amount, date);
    }



    public List<Transaction> getTransactionHistory(String accountNumber) {
        return accounts.findByNumber(accountNumber).getTransactions();
    }

    public BigDecimal getBalance(String accountNumber) {
        return accounts.findByNumber(accountNumber).getBalance();
    }


    public void applyMonthlyInterest(String accountNumber, LocalDate date) {
        accounts.findByNumber(accountNumber).applyMonthlyInterest(date);
    }


    public void applyMonthlyInterestToAll(LocalDate date) {
        for (Account account : accounts.findAll()) {
            if (!account.isFrozen()) {
                account.applyMonthlyInterest(date);
            }
        }
    }

    public void freezeAccount(String accountNumber) {
        accounts.findByNumber(accountNumber).freeze();
    }
}