package com.takatrail;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Keeps every taka amount as an exact decimal with two places. */
public final class Money {
    public static final BigDecimal ZERO = BigDecimal.ZERO.setScale(2);
    /** Amounts up to this value survive the REAL database column without losing a poisha. */
    public static final BigDecimal MAX = new BigDecimal("999999999999.99");

    private Money() {
    }

    /** Parses typed input. Throws ArithmeticException when it has more than two decimal places. */
    public static BigDecimal parseExact(String text) {
        return checkRange(new BigDecimal(text.trim())).setScale(2, RoundingMode.UNNECESSARY);
    }

    /** Parses an older backup value, which may have more than two decimal places. */
    public static BigDecimal parseRounded(String text) {
        return checkRange(new BigDecimal(text.trim())).setScale(2, RoundingMode.HALF_UP);
    }

    /** Converts a value read from a REAL database column. */
    public static BigDecimal fromDatabase(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
    }

    private static BigDecimal checkRange(BigDecimal value) {
        // Checked before setScale, because a value such as 1e999999999 would exhaust memory there.
        if (value.abs().compareTo(MAX) > 0) {
            throw new IllegalArgumentException("Amount is too large.");
        }
        return value;
    }
}
