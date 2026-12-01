package com.cihancalman.bank.exception;

import java.math.BigDecimal;

public class InsufficientFundsException extends BankException {

    public InsufficientFundsException(String accountNumber, BigDecimal requested, BigDecimal available) {
        super("Yetersiz bakiye. Hesap: " + accountNumber
                + ", istenen: " + requested
                + ", kullanılabilir: " + available);
    }
}