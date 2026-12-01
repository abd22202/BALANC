package com.example.balanc.logic;

import com.example.balanc.database.Transaction;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * Pure Java helper for month/year navigation, date-range boundaries, Arabic month formatting,
 * and date-based transaction filtering.
 */
public final class DateRangeHelper {

    public static final String[] ARABIC_MONTHS = {
            "يناير", "فبراير", "مارس", "أبريل", "مايو", "يونيو",
            "يوليو", "أغسطس", "سبتمبر", "أكتوبر", "نوفمبر", "ديسمبر"
    };

    private DateRangeHelper() {
    }

    /**
     * Immutable year + zero-based month (0 = January, 11 = December) value object.
     */
    public static final class MonthYear {
        private final int year;
        private final int month;

        public MonthYear(int year, int month) {
            this.year = year;
            this.month = month;
        }

        public int getYear() {
            return year;
        }

        public int getMonth() {
            return month;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof MonthYear)) return false;
            MonthYear monthYear = (MonthYear) o;
            return year == monthYear.year && month == monthYear.month;
        }

        @Override
        public int hashCode() {
            return Objects.hash(year, month);
        }
    }

    /**
     * Shifts a (year, month) pair by {@code delta} months across year boundaries.
     */
    public static MonthYear shiftMonth(int year, int month, int delta) {
        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(year, month, 1);
        cal.add(Calendar.MONTH, delta);
        return new MonthYear(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH));
    }

    /**
     * Formats a zero-based month index and year in Arabic (e.g., "يناير 2026").
     */
    public static String formatMonthYear(int month, int year) {
        if (month < 0 || month >= ARABIC_MONTHS.length) {
            throw new IllegalArgumentException("Month must be between 0 and 11, got: " + month);
        }
        return ARABIC_MONTHS[month] + " " + year;
    }

    /**
     * Returns the start timestamp (day 1, 00:00:00.000) of the given month.
     */
    public static Date getMonthStart(int year, int month) {
        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(year, month, 1, 0, 0, 0);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    /**
     * Returns the end timestamp (last day, 23:59:59.999) of the given month.
     */
    public static Date getMonthEnd(int year, int month) {
        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(year, month, 1, 23, 59, 59);
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH));
        cal.set(Calendar.MILLISECOND, 999);
        return cal.getTime();
    }

    /**
     * Returns the start timestamp (Jan 1, 00:00:00.000) of the given year.
     */
    public static Date getYearStart(int year) {
        return getMonthStart(year, Calendar.JANUARY);
    }

    /**
     * Returns the end timestamp (Dec 31, 23:59:59.999) of the given year.
     */
    public static Date getYearEnd(int year) {
        return getMonthEnd(year, Calendar.DECEMBER);
    }

    /**
     * Builds the selectable year range around {@code currentYear}: [currentYear - 2 .. currentYear + 1].
     */
    public static List<Integer> buildYearRange(int currentYear) {
        List<Integer> years = new ArrayList<>();
        for (int y = currentYear - 2; y <= currentYear + 1; y++) {
            years.add(y);
        }
        return years;
    }

    /**
     * Filters transactions occurring in the specified year and zero-based month.
     */
    public static List<Transaction> filterByMonth(List<Transaction> transactions, int year, int month) {
        List<Transaction> result = new ArrayList<>();
        if (transactions == null) {
            return result;
        }
        Calendar cal = Calendar.getInstance();
        for (Transaction t : transactions) {
            if (t == null || t.getDate() == null) {
                continue;
            }
            cal.setTime(t.getDate());
            if (cal.get(Calendar.YEAR) == year && cal.get(Calendar.MONTH) == month) {
                result.add(t);
            }
        }
        return result;
    }

    /**
     * Filters transactions occurring in the specified year.
     */
    public static List<Transaction> filterByYear(List<Transaction> transactions, int year) {
        List<Transaction> result = new ArrayList<>();
        if (transactions == null) {
            return result;
        }
        Calendar cal = Calendar.getInstance();
        for (Transaction t : transactions) {
            if (t == null || t.getDate() == null) {
                continue;
            }
            cal.setTime(t.getDate());
            if (cal.get(Calendar.YEAR) == year) {
                result.add(t);
            }
        }
        return result;
    }
}
