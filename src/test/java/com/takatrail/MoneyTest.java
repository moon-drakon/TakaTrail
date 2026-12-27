package com.takatrail;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class MoneyTest {
    @Test
    void typedAmountsKeepTwoPlaces() {
        assertEquals(new BigDecimal("12.50"), Money.parseExact(" 12.5 "));
        assertEquals(new BigDecimal("7.00"), Money.parseExact("7"));
    }

    @Test
    void typedAmountsWithMorePlacesAreRejected() {
        assertThrows(ArithmeticException.class, () -> Money.parseExact("1.005"));
    }

    @Test
    void backupAmountsWithMorePlacesAreRounded() {
        assertEquals(new BigDecimal("1.01"), Money.parseRounded("1.005"));
    }

    @Test
    void hugeExponentsAreRejectedBeforeScaling() {
        assertThrows(IllegalArgumentException.class, () -> Money.parseExact("1e999999999"));
        assertThrows(IllegalArgumentException.class, () -> Money.parseRounded("-1e999999999"));
    }

    @Test
    void largestAmountSurvivesTheDatabaseType() {
        assertEquals(Money.MAX, Money.fromDatabase(Money.MAX.doubleValue()));
    }
}
