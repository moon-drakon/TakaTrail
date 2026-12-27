package com.takatrail;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;

class BudgetTest {
    private final TransactionManager manager = new TransactionManager(null);

    @Test
    void spendingExactlyTheLimitIsNotExceeded() {
        // With double, 0.10 + 0.20 is 0.30000000000000004 and the app warned about 0.00 taka.
        BigDecimal spent = manager.getCurrentMonthExpense(List.of(expense("0.10"), expense("0.20")));
        Budget budget = new Budget(1, new BigDecimal("0.30"));

        assertFalse(budget.isExceededBy(spent));
        assertEquals(new BigDecimal("0.00"), budget.remainingAfter(spent));
        assertEquals(100.0, budget.percentageUsed(spent));
    }

    @Test
    void onePoishaOverTheLimitIsExceeded() {
        assertTrue(new Budget(1, new BigDecimal("0.30")).isExceededBy(new BigDecimal("0.31")));
    }

    @Test
    void noBudgetIsNeverExceeded() {
        Budget budget = new Budget(1, Money.ZERO);
        assertFalse(budget.isExceededBy(new BigDecimal("500.00")));
        assertEquals(0.0, budget.percentageUsed(new BigDecimal("500.00")));
    }

    @Test
    void thousandSmallExpensesAddUpExactly() {
        List<Transaction> expenses = java.util.stream.Stream.generate(() -> (Transaction) expense("0.10"))
                .limit(1000).toList();
        assertEquals(new BigDecimal("100.00"), manager.calculateTotalExpense(expenses));
    }

    private static Expense expense(String amount) {
        return new Expense(1, new BigDecimal(amount), LocalDate.now(), "Food", "");
    }
}
