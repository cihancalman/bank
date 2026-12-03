package com.cihancalman.bank.factory;


public class SequentialAccountNumberGenerator implements AccountNumberGenerator {

    private int counter = 0;

    @Override
    public String next() {
        counter++;
        return String.format("TR%04d", counter);
    }
}