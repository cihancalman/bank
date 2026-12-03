package com.cihancalman.bank.repository;

import com.cihancalman.bank.account.Account;
import com.cihancalman.bank.exception.AccountNotFoundException;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;


public class InMemoryAccountRepository implements AccountRepository {

    private final Map<String, Account> accounts = new LinkedHashMap<>();

    @Override
    public void save(Account account) {
        accounts.put(account.getAccountNumber(), account);
    }

    @Override
    public Account findByNumber(String accountNumber) {
        Account account = accounts.get(accountNumber);
        if (account == null) {
            throw new AccountNotFoundException(accountNumber);
        }
        return account;
    }

    @Override
    public List<Account> findAll() {
        return List.copyOf(accounts.values());
    }
}