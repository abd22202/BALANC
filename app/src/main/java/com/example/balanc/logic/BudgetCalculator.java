package com.example.balanc.logic;

import com.example.balanc.database.Budget;
import com.example.balanc.database.Transaction;

import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Pure Java calculation logic for monthly overall and per-category budgets.
 */
public final class BudgetCalculator {

    public static final int OVERALL_CATEGORY_ID = -1;

    private BudgetCalculator() {
    }

    /**
     * Aggregated monthly budget limits and expenses.
     */
    public static final class BudgetSummary {
        private final double overallLimit;
        private final double overallSpent;
        private final double remaining;
        private final int progress;
        private final boolean overBudget;
        private final Map<Integer, Double> limitMap;
        private final Map<Integer, Double> spentMap;

        public BudgetSummary(double overallLimit,
                             double overallSpent,
                             double remaining,
                             int progress,
                             boolean overBudget,
                             Map<Integer, Double> limitMap,
                             Map<Integer, Double> spentMap) {
            this.overallLimit = overallLimit;
            this.overallSpent = overallSpent;
            this.remaining = remaining;
            this.progress = progress;
            this.overBudget = overBudget;
            this.limitMap = Collections.unmodifiableMap(limitMap);
            this.spentMap = Collections.unmodifiableMap(spentMap);
        }

        public double getOverallLimit() {
            return overallLimit;
        }

        public double getOverallSpent() {
            return overallSpent;
        }

        public double getRemaining() {
            return remaining;
        }

        public int getProgress() {
            return progress;
        }

        public boolean isOverBudget() {
            return overBudget;
        }

        public Map<Integer, Double> getLimitMap() {
            return limitMap;
        }

        public Map<Integer, Double> getSpentMap() {
            return spentMap;
        }
    }

    /**
     * Computes budget limits map, overall limit, category spent map, overall spent, remaining, and progress.
     */
    public static BudgetSummary calculateSummary(List<Budget> budgets, List<Transaction> transactions) {
        Map<Integer, Double> limitMap = new HashMap<>();
        double overallLimit = 0.0;

        if (budgets != null) {
            for (Budget budget : budgets) {
                if (budget == null) {
                    continue;
                }
                if (budget.getCategoryId() == OVERALL_CATEGORY_ID) {
                    overallLimit = budget.getLimitAmount();
                } else {
                    limitMap.put(budget.getCategoryId(), budget.getLimitAmount());
                }
            }
        }

        Map<Integer, Double> spentMap = new HashMap<>();
        double overallSpent = 0.0;

        if (transactions != null) {
            for (Transaction transaction : transactions) {
                if (transaction == null) {
                    continue;
                }
                if ("expense".equals(transaction.getType())) {
                    int categoryId = transaction.getCategoryId();
                    spentMap.put(categoryId, spentMap.getOrDefault(categoryId, 0.0) + transaction.getAmount());
                    overallSpent += transaction.getAmount();
                }
            }
        }

        double remaining = overallLimit - overallSpent;
        boolean overBudget = remaining < 0;
        int progress = calculateProgress(overallSpent, overallLimit);

        return new BudgetSummary(overallLimit, overallSpent, remaining, progress, overBudget, limitMap, spentMap);
    }

    /**
     * Computes budget usage percentage clamped to {@code [0, 100]}.
     */
    public static int calculateProgress(double spent, double limit) {
        if (limit <= 0 || spent <= 0) {
            return 0;
        }
        int raw = (int) ((spent / limit) * 100);
        return Math.min(raw, 100);
    }

    /**
     * Formats a budget amount with 2 decimal places using US locale digits.
     */
    public static String formatAmount(double amount) {
        return String.format(Locale.US, "%.2f", amount);
    }

    /**
     * Formats the spent label for budget cards.
     */
    public static String formatSpentLabel(double spent) {
        return "المصروف: " + formatAmount(spent);
    }

    /**
     * Formats the budget limit label for category budget rows.
     */
    public static String formatLimitLabel(double limit) {
        return "الميزانية: " + formatAmount(limit);
    }

    /**
     * Formats the remaining budget label for the overall summary card.
     */
    public static String formatRemainingLabel(double remaining) {
        return "المتبقي: " + formatAmount(remaining);
    }
}
