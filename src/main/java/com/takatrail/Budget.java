package com.takatrail;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class Budget {
    private final int userId;
    private BigDecimal monthlyLimit;

    public Budget(int userId, BigDecimal monthlyLimit) {
        this.userId = userId;
        this.monthlyLimit = monthlyLimit;
    }

    public int getUserId() {
        return userId;
    }

    public BigDecimal getMonthlyLimit() {
        return monthlyLimit;
    }

    public void setMonthlyLimit(BigDecimal monthlyLimit) {
        this.monthlyLimit = monthlyLimit;
    }

    public BigDecimal remainingAfter(BigDecimal expense) {
        return monthlyLimit.subtract(expense);
    }

    public boolean isSet() {
        return monthlyLimit.signum() > 0;
    }

    /** Spending exactly the limit is still within the budget. */
    public boolean isExceededBy(BigDecimal expense) {
        return isSet() && expense.compareTo(monthlyLimit) > 0;
    }

    /** Percentage for display only. Use isExceededBy to decide whether the budget is exceeded. */
    public double percentageUsed(BigDecimal expense) {
        return isSet()
                ? expense.multiply(BigDecimal.valueOf(100)).divide(monthlyLimit, 4, RoundingMode.HALF_UP).doubleValue()
                : 0;
    }
}
