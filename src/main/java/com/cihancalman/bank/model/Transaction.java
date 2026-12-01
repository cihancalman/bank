package com.cihancalman.bank.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public record Transaction(
        TransactionType type,
        BigDecimal amount,
        LocalDate date,
        BigDecimal balanceAfter
) {
}