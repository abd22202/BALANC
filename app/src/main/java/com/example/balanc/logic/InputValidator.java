package com.example.balanc.logic;

/**
 * Plain Java validation and normalization helpers for transactions, budgets, categories, and settings.
 */
public final class InputValidator {

    public static final String DEFAULT_TRANSACTION_CATEGORY_ICON = "📁";
    public static final String DEFAULT_CATEGORY_ICON_PLACEHOLDER = "ادخل رمز او اختصار الفئة";
    public static final int[] TRANSACTION_CATEGORY_COLORS = {
            0xFFFF5722, 0xFF2196F3, 0xFF4CAF50, 0xFFFFC107, 0xFFE91E63, 0xFF9C27B0
    };
    public static final int[] CATEGORY_PALETTE_COLORS = {
            0xFF6200EE, 0xFF4CAF50, 0xFFFF5722, 0xFF2196F3, 0xFFFFC107, 0xFFE91E63, 0xFF9C27B0
    };

    private InputValidator() {
    }

    /**
     * Parses and validates a transaction amount string.
     *
     * @param rawAmount user input string
     * @return positive finite amount
     * @throws IllegalArgumentException if input is empty, non-numeric, non-finite, or {@code <= 0}
     */
    public static double parseTransactionAmount(String rawAmount) {
        if (rawAmount == null || rawAmount.trim().isEmpty()) {
            throw new IllegalArgumentException("أدخل المبلغ");
        }
        double amount;
        try {
            amount = Double.parseDouble(rawAmount.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("أدخل مبلغاً صحيحاً أكبر من صفر", e);
        }
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("أدخل مبلغاً صحيحاً أكبر من صفر");
        }
        return amount;
    }

    /**
     * Parses and validates a budget limit string. Zero is allowed to clear/disable a limit.
     *
     * @param rawAmount user input string
     * @return non-negative finite amount
     * @throws IllegalArgumentException if input is empty, non-numeric, non-finite, or {@code < 0}
     */
    public static double parseBudgetAmount(String rawAmount) {
        if (rawAmount == null || rawAmount.trim().isEmpty()) {
            throw new IllegalArgumentException("أدخل المبلغ");
        }
        double amount;
        try {
            amount = Double.parseDouble(rawAmount.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("مبلغ غير صحيح", e);
        }
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount < 0) {
            throw new IllegalArgumentException("مبلغ غير صحيح");
        }
        return amount;
    }

    /**
     * Checks whether a valid category has been selected.
     */
    public static boolean isCategorySelected(int categoryId) {
        return categoryId != -1;
    }

    /**
     * Trims and validates a category name.
     *
     * @throws IllegalArgumentException if null or blank
     */
    public static String normalizeCategoryName(String rawName) {
        if (rawName == null || rawName.trim().isEmpty()) {
            throw new IllegalArgumentException("أدخل اسم الفئة");
        }
        return rawName.trim();
    }

    /**
     * Trims a category icon string and falls back to {@code fallbackIcon} if blank.
     */
    public static String normalizeCategoryIcon(String rawIcon, String fallbackIcon) {
        if (rawIcon == null || rawIcon.trim().isEmpty()) {
            return fallbackIcon;
        }
        return rawIcon.trim();
    }

    /**
     * Picks a color from {@code palette} using a normalized random value in {@code [0, 1)}.
     */
    public static int pickColor(int[] palette, double randomValue) {
        if (palette == null || palette.length == 0) {
            throw new IllegalArgumentException("Palette must not be empty");
        }
        double clamped = Math.max(0.0, Math.min(randomValue, 0.999999999));
        int index = (int) (clamped * palette.length);
        return palette[index];
    }

    /**
     * Picks a random color from {@code palette}.
     */
    public static int getRandomColor(int[] palette) {
        return pickColor(palette, Math.random());
    }

    /**
     * Finds the spinner index matching {@code savedCode} in {@code currencyCodes}, defaulting to 0.
     */
    public static int resolveCurrencyIndex(String[] currencyCodes, String savedCode) {
        if (currencyCodes == null || currencyCodes.length == 0 || savedCode == null) {
            return 0;
        }
        for (int i = 0; i < currencyCodes.length; i++) {
            if (savedCode.equals(currencyCodes[i])) {
                return i;
            }
        }
        return 0;
    }
}
