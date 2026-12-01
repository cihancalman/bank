package com.cihancalman.bank.exception;

public class SameAccountTransferException extends BankException {

    public SameAccountTransferException(String accountNumber) {
        super("Bir hesaptan kendisine transfer yapılamaz: " + accountNumber);
    }
}