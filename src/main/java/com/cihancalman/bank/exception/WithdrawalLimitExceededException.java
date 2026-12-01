package com.cihancalman.bank.exception;

public class WithdrawalLimitExceededException extends BankException {

    public WithdrawalLimitExceededException(String accountNumber, int monthlyLimit) {
        super("Aylık para çekme limiti (" + monthlyLimit + ") doldu. Hesap: " + accountNumber);
    }
}