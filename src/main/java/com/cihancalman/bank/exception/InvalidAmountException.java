package com.cihancalman.bank.exception;

import java.math.BigDecimal;

public class InvalidAmountException extends BankException {

    public InvalidAmountException(BigDecimal amount) {
        super("Tutar sıfırdan büyük olmalıdır, verilen: " + amount);
    }
}