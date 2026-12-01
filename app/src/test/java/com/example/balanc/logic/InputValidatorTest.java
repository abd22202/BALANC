package com.example.balanc.logic;

import org.junit.Test;

import static org.junit.Assert.*;

public class InputValidatorTest {

    @Test
    public void parseTransactionAmount_validInputs_returnsParsedDouble() {
        assertEquals(150.5, InputValidator.parseTransactionAmount("150.5"), 0.0001);
        assertEquals(42.0, InputValidator.parseTransactionAmount("  42 "), 0.0001);
        assertEquals(0.01, InputValidator.parseTransactionAmount("0.01"), 0.0001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void parseTransactionAmount_null_throws() {
        InputValidator.parseTransactionAmount(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void parseTransactionAmount_blank_throws() {
        InputValidator.parseTransactionAmount("   ");
    }

    @Test(expected = IllegalArgumentException.class)
    public void parseTransactionAmount_zero_throws() {
        InputValidator.parseTransactionAmount("0");
    }

    @Test(expected = IllegalArgumentException.class)
    public void parseTransactionAmount_negative_throws() {
        InputValidator.parseTransactionAmount("-25.5");
    }

    @Test(expected = IllegalArgumentException.class)
    public void parseTransactionAmount_nonNumeric_throws() {
        InputValidator.parseTransactionAmount("abc");
    }

    @Test(expected = IllegalArgumentException.class)
    public void parseTransactionAmount_nanOrInfinity_throws() {
        InputValidator.parseTransactionAmount("NaN");
    }

    @Test(expected = IllegalArgumentException.class)
    public void parseTransactionAmount_infinity_throws() {
        InputValidator.parseTransactionAmount("Infinity");
    }

    @Test
    public void parseBudgetAmount_validAndZero_returnsParsedDouble() {
        assertEquals(0.0, InputValidator.parseBudgetAmount("0"), 0.0001);
        assertEquals(1200.75, InputValidator.parseBudgetAmount(" 1200.75 "), 0.0001);
    }

    @Test(expected = IllegalArgumentException.class)
    public void parseBudgetAmount_empty_throws() {
        InputValidator.parseBudgetAmount("");
    }

    @Test(expected = IllegalArgumentException.class)
    public void parseBudgetAmount_negative_throws() {
        InputValidator.parseBudgetAmount("-1");
    }

    @Test(expected = IllegalArgumentException.class)
    public void parseBudgetAmount_invalidText_throws() {
        InputValidator.parseBudgetAmount("12.3.4");
    }

    @Test(expected = IllegalArgumentException.class)
    public void parseBudgetAmount_nan_throws() {
        InputValidator.parseBudgetAmount("NaN");
    }

    @Test
    public void isCategorySelected_distinguishesUnselectedSentinel() {
        assertFalse(InputValidator.isCategorySelected(-1));
        assertTrue(InputValidator.isCategorySelected(0));
        assertTrue(InputValidator.isCategorySelected(5));
    }

    @Test
    public void normalizeCategoryName_trimsValidName() {
        assertEquals("طعام", InputValidator.normalizeCategoryName("  طعام  "));
    }

    @Test(expected = IllegalArgumentException.class)
    public void normalizeCategoryName_null_throws() {
        InputValidator.normalizeCategoryName(null);
    }

    @Test(expected = IllegalArgumentException.class)
    public void normalizeCategoryName_blank_throws() {
        InputValidator.normalizeCategoryName("   ");
    }

    @Test
    public void normalizeCategoryIcon_returnsTrimmedOrFallback() {
        assertEquals("🍔", InputValidator.normalizeCategoryIcon(" 🍔 ", "📁"));
        assertEquals("📁", InputValidator.normalizeCategoryIcon("", "📁"));
        assertEquals("📁", InputValidator.normalizeCategoryIcon("   ", "📁"));
        assertEquals("📁", InputValidator.normalizeCategoryIcon(null, "📁"));
    }

    @Test
    public void pickColor_selectsExpectedIndexAcrossBounds() {
        int[] palette = {0x111111, 0x222222, 0x333333};
        assertEquals(0x111111, InputValidator.pickColor(palette, 0.0));
        assertEquals(0x222222, InputValidator.pickColor(palette, 0.5));
        assertEquals(0x333333, InputValidator.pickColor(palette, 0.99));
        assertEquals(0x111111, InputValidator.pickColor(palette, -0.5));
        assertEquals(0x333333, InputValidator.pickColor(palette, 1.5));
    }

    @Test(expected = IllegalArgumentException.class)
    public void pickColor_emptyPalette_throws() {
        InputValidator.pickColor(new int[0], 0.2);
    }

    @Test
    public void getRandomColor_returnsColorFromPalette() {
        int chosen = InputValidator.getRandomColor(InputValidator.CATEGORY_PALETTE_COLORS);
        boolean found = false;
        for (int color : InputValidator.CATEGORY_PALETTE_COLORS) {
            if (color == chosen) {
                found = true;
                break;
            }
        }
        assertTrue(found);
    }

    @Test
    public void resolveCurrencyIndex_handlesMatchesAndFallbacks() {
        String[] codes = {"ILS", "JOD", "USD"};
        assertEquals(0, InputValidator.resolveCurrencyIndex(codes, "ILS"));
        assertEquals(1, InputValidator.resolveCurrencyIndex(codes, "JOD"));
        assertEquals(2, InputValidator.resolveCurrencyIndex(codes, "USD"));
        assertEquals(0, InputValidator.resolveCurrencyIndex(codes, "EUR"));
        assertEquals(0, InputValidator.resolveCurrencyIndex(codes, null));
        assertEquals(0, InputValidator.resolveCurrencyIndex(new String[0], "USD"));
    }
}
