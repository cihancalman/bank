package com.cihancalman.bank.factory;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SequentialAccountNumberGeneratorTest {

    @Test
    void firstNumberIsTR0001() {
        AccountNumberGenerator generator = new SequentialAccountNumberGenerator();
        assertEquals("TR0001", generator.next());
    }

    @Test
    void consecutiveCallsProduceIncreasingUniqueNumbers() {
        AccountNumberGenerator generator = new SequentialAccountNumberGenerator();
        String first = generator.next();
        String second = generator.next();
        assertEquals("TR0002", second);
        assertNotEquals(first, second);
    }
}