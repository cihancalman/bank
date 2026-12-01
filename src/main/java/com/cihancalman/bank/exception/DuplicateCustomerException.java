package com.cihancalman.bank.exception;

public class DuplicateCustomerException extends BankException {

    public DuplicateCustomerException(String customerId) {
        super("Bu kimlikle kayıtlı bir müşteri zaten var: " + customerId);
    }
}