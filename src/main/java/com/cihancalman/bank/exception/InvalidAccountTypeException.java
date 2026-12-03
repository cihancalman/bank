package com.cihancalman.bank.exception;


public class InvalidAccountTypeException extends BankException {

    public InvalidAccountTypeException() {
        super("Hesap türü belirtilmelidir (CHECKING veya SAVINGS).");
    }
}