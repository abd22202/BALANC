package com.example.balanc.logic;

import com.example.balanc.database.Budget;
import com.example.balanc.database.Transaction;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;

public class BudgetCalculatorTest {

    @Test
    public void calculateSummary_aggregatesLimitsAndExpensesOnly() {
        List<Budget> budgets = Arrays.asList(
                new Budget(5, 2026, -1, 1000.0),
                new Budget(5, 2026, 1, 400.0),
                new Budget(5, 2026, 2, 300.0),
                null
        );
        Date now = new Date();
        List<Transaction> transactions = Arrays.asList(
                new Transaction(150.0, "expense", 1, now, "Groceries"),
                new Transaction(50.0, "expense", 1, now, "Snacks"),
                new Transaction(100.0, "expense", 2, now, "Bus"),
                new Transaction(2000.0, "income", 3, now, "Salary"),
                null
        );

        BudgetCalculator.BudgetSummary summary = BudgetCalculator.calculateSummary(budgets, transactions);

        assertEquals(1000.0, summary.getOverallLimit(), 0.0001);
        assertEquals(300.0, summary.getOverallSpent(), 0.0001);
        assertEquals(700.0, summary.getRemaining(), 0.0001);
        assertFalse(summary.isOverBudget());
        assertEquals(30, summary.getProgress());
        assertEquals(400.0, summary.getLimitMap().get(1), 0.0001);
        assertEquals(300.0, summary.getLimitMap().get(2), 0.0001);
        assertFalse(summary.getLimitMap().containsKey(-1));
        assertEquals(200.0, summary.getSpentMap().get(1), 0.0001);
        assertEquals(100.0, summary.getSpentMap().get(2), 0.0001);
    }

    @Test
    public void calculateSummary_overBudgetClampsProgressAndMarksOverBudget() {
        List<Budget> budgets = Collections.singletonList(new Budget(5, 2026, -1, 500.0));
        List<Transaction> transactions = Arrays.asList(
                new Transaction(450.0, "expense", 1, new Date(), "Rent"),
                new Transaction(200.0, "expense", 2, new Date(), "Utilities")
        );

        BudgetCalculator.BudgetSummary summary = BudgetCalculator.calculateSummary(budgets, transactions);

        assertEquals(500.0, summary.getOverallLimit(), 0.0001);
        assertEquals(650.0, summary.getOverallSpent(), 0.0001);
        assertEquals(-150.0, summary.getRemaining(), 0.0001);
        assertTrue(summary.isOverBudget());
        assertEquals(100, summary.getProgress());
    }

    @Test
    public void calculateSummary_handlesNullInputs() {
        BudgetCalculator.BudgetSummary summary = BudgetCalculator.calculateSummary(null, null);

        assertEquals(0.0, summary.getOverallLimit(), 0.0001);
        assertEquals(0.0, summary.getOverallSpent(), 0.0001);
        assertEquals(0.0, summary.getRemaining(), 0.0001);
        assertFalse(summary.isOverBudget());
        assertEquals(0, summary.getProgress());
        assertTrue(summary.getLimitMap().isEmpty());
        assertTrue(summary.getSpentMap().isEmpty());
    }

    @Test
    public void calculateProgress_handlesEdgeValues() {
        assertEquals(0, BudgetCalculator.calculateProgress(50.0, 0.0));
        assertEquals(0, BudgetCalculator.calculateProgress(50.0, -10.0));
        assertEquals(0, BudgetCalculator.calculateProgress(-5.0, 100.0));
        assertEquals(25, BudgetCalculator.calculateProgress(25.0, 100.0));
        assertEquals(100, BudgetCalculator.calculateProgress(150.0, 100.0));
    }

    @Test
    public void formatLabels_formatNumbersWithTwoDecimals() {
        assertEquals("0.00", BudgetCalculator.formatAmount(0));
        assertEquals("1250.50", BudgetCalculator.formatAmount(1250.5));
        assertEquals("المصروف: 300.00", BudgetCalculator.formatSpentLabel(300.0));
        assertEquals("الميزانية: 1000.00", BudgetCalculator.formatLimitLabel(1000.0));
        assertEquals("المتبقي: -50.25", BudgetCalculator.formatRemainingLabel(-50.25));
    }
}
