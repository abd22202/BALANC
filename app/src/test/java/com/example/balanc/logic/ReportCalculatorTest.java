package com.example.balanc.logic;

import com.example.balanc.database.Category;
import com.example.balanc.database.Transaction;

import org.junit.Test;

import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.*;

public class ReportCalculatorTest {

    private static Date makeMonthDate(int year, int month, int day) {
        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(year, month, day, 12, 0, 0);
        return cal.getTime();
    }

    @Test
    public void calculateBalanceSummary_computesIncomeExpenseAndNetBalance() {
        Date d = new Date();
        List<Transaction> list = Arrays.asList(
                new Transaction(1500.0, "income", 1, d, "Salary"),
                new Transaction(500.0, "income", 1, d, "Bonus"),
                new Transaction(750.0, "expense", 2, d, "Rent"),
                new Transaction(250.5, "expense", 3, d, "Food"),
                null
        );

        ReportCalculator.BalanceSummary summary = ReportCalculator.calculateBalanceSummary(list);
        assertEquals(2000.0, summary.getTotalIncome(), 0.0001);
        assertEquals(1000.5, summary.getTotalExpense(), 0.0001);
        assertEquals(999.5, summary.getBalance(), 0.0001);
    }

    @Test
    public void calculateBalanceSummary_emptyOrNull_returnsZeroes() {
        ReportCalculator.BalanceSummary summary = ReportCalculator.calculateBalanceSummary(null);
        assertEquals(0.0, summary.getTotalIncome(), 0.0001);
        assertEquals(0.0, summary.getTotalExpense(), 0.0001);
        assertEquals(0.0, summary.getBalance(), 0.0001);
    }

    @Test
    public void calculateExpenseByCategory_sumsExpensesAndIgnoresIncome() {
        Date d = new Date();
        List<Transaction> list = Arrays.asList(
                new Transaction(100.0, "expense", 1, d, ""),
                new Transaction(50.0, "expense", 1, d, ""),
                new Transaction(75.0, "expense", 2, d, ""),
                new Transaction(900.0, "income", 1, d, ""),
                null
        );

        Map<Integer, Double> result = ReportCalculator.calculateExpenseByCategory(list);
        assertEquals(2, result.size());
        assertEquals(150.0, result.get(1), 0.0001);
        assertEquals(75.0, result.get(2), 0.0001);
        assertTrue(ReportCalculator.calculateExpenseByCategory(null).isEmpty());
    }

    @Test
    public void mapAndResolveCategoryNames_handlesKnownAndMissingCategories() {
        Category c1 = new Category("طعام", "🍔", 1);
        c1.setId(10);
        Category c2 = new Category("مواصلات", "🚌", 2);
        c2.setId(20);

        Map<Integer, String> names = ReportCalculator.mapCategoryNames(Arrays.asList(c1, c2, null));
        assertEquals("طعام", ReportCalculator.resolveCategoryName(names, 10));
        assertEquals("مواصلات", ReportCalculator.resolveCategoryName(names, 20));
        assertEquals("أخرى", ReportCalculator.resolveCategoryName(names, 999));
        assertEquals("أخرى", ReportCalculator.resolveCategoryName(null, 10));
        assertTrue(ReportCalculator.mapCategoryNames(null).isEmpty());
    }

    @Test
    public void calculateMonthlyTotals_aggregatesAcrossMonthsAndSkipsNullDates() {
        List<Transaction> list = Arrays.asList(
                new Transaction(1000.0, "income", 1, makeMonthDate(2026, Calendar.JANUARY, 5), ""),
                new Transaction(200.0, "expense", 2, makeMonthDate(2026, Calendar.JANUARY, 10), ""),
                new Transaction(300.0, "expense", 2, makeMonthDate(2026, Calendar.DECEMBER, 20), ""),
                new Transaction(400.0, "income", 1, makeMonthDate(2026, Calendar.DECEMBER, 25), ""),
                new Transaction(99.0, "expense", 1, null, ""),
                null
        );

        ReportCalculator.MonthlyTotals totals = ReportCalculator.calculateMonthlyTotals(list);
        double[] income = totals.getIncomeByMonth();
        double[] expense = totals.getExpenseByMonth();

        assertEquals(12, income.length);
        assertEquals(12, expense.length);
        assertEquals(1000.0, income[Calendar.JANUARY], 0.0001);
        assertEquals(200.0, expense[Calendar.JANUARY], 0.0001);
        assertEquals(0.0, income[Calendar.JUNE], 0.0001);
        assertEquals(400.0, income[Calendar.DECEMBER], 0.0001);
        assertEquals(300.0, expense[Calendar.DECEMBER], 0.0001);

        // Verify defensive copy
        income[0] = -999.0;
        assertEquals(1000.0, totals.getIncomeByMonth()[0], 0.0001);
        assertEquals(0.0, ReportCalculator.calculateMonthlyTotals(null).getIncomeByMonth()[0], 0.0001);
    }

    @Test
    public void filterByType_filtersAllIncomeAndExpense() {
        Date d = new Date();
        Transaction t1 = new Transaction(100.0, "income", 1, d, "");
        Transaction t2 = new Transaction(50.0, "expense", 2, d, "");
        List<Transaction> input = Arrays.asList(t1, t2, null);

        assertEquals(2, ReportCalculator.filterByType(input, "all").size());
        assertEquals(2, ReportCalculator.filterByType(input, null).size());
        assertEquals(Collections.singletonList(t1), ReportCalculator.filterByType(input, "income"));
        assertEquals(Collections.singletonList(t2), ReportCalculator.filterByType(input, "expense"));
        assertTrue(ReportCalculator.filterByType(null, "income").isEmpty());
    }

    @Test
    public void filterByCategory_matchesExactCategoryId() {
        Date d = new Date();
        Transaction t1 = new Transaction(100.0, "expense", 5, d, "");
        Transaction t2 = new Transaction(50.0, "expense", 7, d, "");
        List<Transaction> input = Arrays.asList(t1, t2, null);

        assertEquals(Collections.singletonList(t1), ReportCalculator.filterByCategory(input, 5));
        assertTrue(ReportCalculator.filterByCategory(input, 99).isEmpty());
        assertTrue(ReportCalculator.filterByCategory(null, 5).isEmpty());
    }

    @Test
    public void formattingHelpers_formatAmountsSignsAndCategoryLabels() {
        assertEquals("0.00", ReportCalculator.formatAmount(0.0));
        assertEquals("42.50", ReportCalculator.formatAmount(42.5));
        assertEquals("+250.00", ReportCalculator.formatSignedAmount("income", 250.0));
        assertEquals("-99.95", ReportCalculator.formatSignedAmount("expense", 99.95));
        assertEquals("-10.00", ReportCalculator.formatSignedAmount(null, 10.0));
        assertEquals("فئة 7", ReportCalculator.formatCategoryLabel(7));
    }
}
