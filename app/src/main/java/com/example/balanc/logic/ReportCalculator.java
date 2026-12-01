package com.example.balanc.logic;

import com.example.balanc.database.Category;
import com.example.balanc.database.Transaction;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Pure Java calculations and filtering for dashboard summaries, chart reports, and transaction lists.
 */
public final class ReportCalculator {

    public static final String DEFAULT_OTHER_CATEGORY = "أخرى";

    private ReportCalculator() {
    }

    /**
     * Income, expense, and net balance summary.
     */
    public static final class BalanceSummary {
        private final double totalIncome;
        private final double totalExpense;
        private final double balance;

        public BalanceSummary(double totalIncome, double totalExpense, double balance) {
            this.totalIncome = totalIncome;
            this.totalExpense = totalExpense;
            this.balance = balance;
        }

        public double getTotalIncome() {
            return totalIncome;
        }

        public double getTotalExpense() {
            return totalExpense;
        }

        public double getBalance() {
            return balance;
        }
    }

    /**
     * 12-month arrays of income and expense totals (index 0 = Jan, 11 = Dec).
     */
    public static final class MonthlyTotals {
        private final double[] incomeByMonth;
        private final double[] expenseByMonth;

        public MonthlyTotals(double[] incomeByMonth, double[] expenseByMonth) {
            this.incomeByMonth = incomeByMonth;
            this.expenseByMonth = expenseByMonth;
        }

        public double[] getIncomeByMonth() {
            return incomeByMonth.clone();
        }

        public double[] getExpenseByMonth() {
            return expenseByMonth.clone();
        }
    }

    /**
     * Calculates total income, total expense, and net balance for a list of transactions.
     */
    public static BalanceSummary calculateBalanceSummary(List<Transaction> transactions) {
        double totalIncome = 0.0;
        double totalExpense = 0.0;
        if (transactions != null) {
            for (Transaction t : transactions) {
                if (t == null) {
                    continue;
                }
                if ("income".equals(t.getType())) {
                    totalIncome += t.getAmount();
                } else {
                    totalExpense += t.getAmount();
                }
            }
        }
        return new BalanceSummary(totalIncome, totalExpense, totalIncome - totalExpense);
    }

    /**
     * Aggregates expense amounts per categoryId.
     */
    public static Map<Integer, Double> calculateExpenseByCategory(List<Transaction> transactions) {
        Map<Integer, Double> expenseByCategory = new HashMap<>();
        if (transactions == null) {
            return expenseByCategory;
        }
        for (Transaction t : transactions) {
            if (t != null && "expense".equals(t.getType())) {
                expenseByCategory.put(
                        t.getCategoryId(),
                        expenseByCategory.getOrDefault(t.getCategoryId(), 0.0) + t.getAmount()
                );
            }
        }
        return expenseByCategory;
    }

    /**
     * Builds a map from category ID to category name.
     */
    public static Map<Integer, String> mapCategoryNames(List<Category> categories) {
        Map<Integer, String> names = new HashMap<>();
        if (categories == null) {
            return names;
        }
        for (Category cat : categories) {
            if (cat != null) {
                names.put(cat.getId(), cat.getName());
            }
        }
        return names;
    }

    /**
     * Resolves a category display name with an Arabic fallback if missing.
     */
    public static String resolveCategoryName(Map<Integer, String> categoryNames, int categoryId) {
        if (categoryNames == null) {
            return DEFAULT_OTHER_CATEGORY;
        }
        return categoryNames.getOrDefault(categoryId, DEFAULT_OTHER_CATEGORY);
    }

    /**
     * Aggregates monthly income and expense totals (months 0-11) for the provided transactions.
     */
    public static MonthlyTotals calculateMonthlyTotals(List<Transaction> transactions) {
        double[] incomeByMonth = new double[12];
        double[] expenseByMonth = new double[12];

        if (transactions != null) {
            Calendar transCal = Calendar.getInstance();
            for (Transaction t : transactions) {
                if (t == null || t.getDate() == null) {
                    continue;
                }
                transCal.setTime(t.getDate());
                int month = transCal.get(Calendar.MONTH);
                if ("income".equals(t.getType())) {
                    incomeByMonth[month] += t.getAmount();
                } else {
                    expenseByMonth[month] += t.getAmount();
                }
            }
        }
        return new MonthlyTotals(incomeByMonth, expenseByMonth);
    }

    /**
     * Filters transactions by type ("all", "income", "expense").
     */
    public static List<Transaction> filterByType(List<Transaction> transactions, String type) {
        List<Transaction> filtered = new ArrayList<>();
        if (transactions == null) {
            return filtered;
        }
        boolean includeAll = type == null || "all".equals(type);
        for (Transaction t : transactions) {
            if (t == null) {
                continue;
            }
            if (includeAll || type.equals(t.getType())) {
                filtered.add(t);
            }
        }
        return filtered;
    }

    /**
     * Filters transactions belonging to a specific {@code categoryId}.
     */
    public static List<Transaction> filterByCategory(List<Transaction> transactions, int categoryId) {
        List<Transaction> filtered = new ArrayList<>();
        if (transactions == null) {
            return filtered;
        }
        for (Transaction t : transactions) {
            if (t != null && t.getCategoryId() == categoryId) {
                filtered.add(t);
            }
        }
        return filtered;
    }

    /**
     * Formats a monetary amount with two decimal places (e.g. "125.50").
     */
    public static String formatAmount(double amount) {
        return String.format(Locale.US, "%.2f", amount);
    }

    /**
     * Formats a transaction amount prefixed with '+' for income or '-' for expenses.
     */
    public static String formatSignedAmount(String type, double amount) {
        String prefix = "income".equals(type) ? "+" : "-";
        return prefix + formatAmount(amount);
    }

    /**
     * Formats a fallback category label when only a category ID is available.
     */
    public static String formatCategoryLabel(int categoryId) {
        return "فئة " + categoryId;
    }
}
