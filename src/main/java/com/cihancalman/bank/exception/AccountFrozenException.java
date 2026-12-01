package com.cihancalman.bank.exception;

public class AccountFrozenException extends BankException {

    public AccountFrozenException(String accountNumber) {
        super("Hesap dondurulmuş, işlem yapılamaz: " + accountNumber);
    }
}