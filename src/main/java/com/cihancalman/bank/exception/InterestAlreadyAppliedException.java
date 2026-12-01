package com.cihancalman.bank.exception;

import java.time.YearMonth;

public class InterestAlreadyAppliedException extends BankException {

    public InterestAlreadyAppliedException(String accountNumber, YearMonth month) {
        super("Bu ay için faiz zaten uygulandı. Hesap: " + accountNumber + ", ay: " + month);
    }
}