package com.cihancalman.bank.repository;

import com.cihancalman.bank.account.Account;

import java.util.List;


public interface AccountRepository {

    void save(Account account);


    Account findByNumber(String accountNumber);

    List<Account> findAll();
}