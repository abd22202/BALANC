package com.example.balanc.logic;

import com.example.balanc.database.Transaction;

import org.junit.Test;

import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import static org.junit.Assert.*;

public class DateRangeHelperTest {

    private static Date makeDate(int year, int month, int day, int hour, int min, int sec) {
        Calendar cal = Calendar.getInstance();
        cal.clear();
        cal.set(year, month, day, hour, min, sec);
        cal.set(Calendar.MILLISECOND, 0);
        return cal.getTime();
    }

    @Test
    public void shiftMonth_handlesYearBoundariesAndMultiMonthDeltas() {
        assertEquals(new DateRangeHelper.MonthYear(2026, Calendar.FEBRUARY),
                DateRangeHelper.shiftMonth(2026, Calendar.JANUARY, 1));
        assertEquals(new DateRangeHelper.MonthYear(2025, Calendar.DECEMBER),
                DateRangeHelper.shiftMonth(2026, Calendar.JANUARY, -1));
        assertEquals(new DateRangeHelper.MonthYear(2027, Calendar.JANUARY),
                DateRangeHelper.shiftMonth(2026, Calendar.DECEMBER, 1));
        assertEquals(new DateRangeHelper.MonthYear(2025, Calendar.NOVEMBER),
                DateRangeHelper.shiftMonth(2026, Calendar.DECEMBER, -13));
    }

    @Test
    public void formatMonthYear_formatsAllMonthsInArabic() {
        assertEquals("يناير 2026", DateRangeHelper.formatMonthYear(Calendar.JANUARY, 2026));
        assertEquals("ديسمبر 2026", DateRangeHelper.formatMonthYear(Calendar.DECEMBER, 2026));
    }

    @Test(expected = IllegalArgumentException.class)
    public void formatMonthYear_negativeMonth_throws() {
        DateRangeHelper.formatMonthYear(-1, 2026);
    }

    @Test(expected = IllegalArgumentException.class)
    public void formatMonthYear_monthOutOfRange_throws() {
        DateRangeHelper.formatMonthYear(12, 2026);
    }

    @Test
    public void monthYear_gettersEqualsAndHashCode() {
        DateRangeHelper.MonthYear a = new DateRangeHelper.MonthYear(2026, 5);
        DateRangeHelper.MonthYear b = new DateRangeHelper.MonthYear(2026, 5);
        DateRangeHelper.MonthYear c = new DateRangeHelper.MonthYear(2026, 6);
        assertEquals(2026, a.getYear());
        assertEquals(5, a.getMonth());
        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, c);
        assertNotEquals(a, "not-a-month");
    }

    @Test
    public void getMonthStartAndEnd_respectsLeapAndNonLeapFebruary() {
        Calendar cal = Calendar.getInstance();

        Date feb2024Start = DateRangeHelper.getMonthStart(2024, Calendar.FEBRUARY);
        Date feb2024End = DateRangeHelper.getMonthEnd(2024, Calendar.FEBRUARY);
        cal.setTime(feb2024Start);
        assertEquals(1, cal.get(Calendar.DAY_OF_MONTH));
        assertEquals(0, cal.get(Calendar.HOUR_OF_DAY));
        cal.setTime(feb2024End);
        assertEquals(29, cal.get(Calendar.DAY_OF_MONTH));
        assertEquals(23, cal.get(Calendar.HOUR_OF_DAY));
        assertEquals(59, cal.get(Calendar.MINUTE));
        assertEquals(59, cal.get(Calendar.SECOND));

        Date feb2025End = DateRangeHelper.getMonthEnd(2025, Calendar.FEBRUARY);
        cal.setTime(feb2025End);
        assertEquals(28, cal.get(Calendar.DAY_OF_MONTH));
    }

    @Test
    public void getYearStartAndEnd_spansFullCalendarYear() {
        Calendar cal = Calendar.getInstance();

        cal.setTime(DateRangeHelper.getYearStart(2026));
        assertEquals(2026, cal.get(Calendar.YEAR));
        assertEquals(Calendar.JANUARY, cal.get(Calendar.MONTH));
        assertEquals(1, cal.get(Calendar.DAY_OF_MONTH));

        cal.setTime(DateRangeHelper.getYearEnd(2026));
        assertEquals(2026, cal.get(Calendar.YEAR));
        assertEquals(Calendar.DECEMBER, cal.get(Calendar.MONTH));
        assertEquals(31, cal.get(Calendar.DAY_OF_MONTH));
        assertEquals(23, cal.get(Calendar.HOUR_OF_DAY));
    }

    @Test
    public void buildYearRange_returnsFourYearsCenteredAroundCurrent() {
        assertEquals(Arrays.asList(2024, 2025, 2026, 2027), DateRangeHelper.buildYearRange(2026));
    }

    @Test
    public void filterByMonthAndYear_filtersCorrectlyAndHandlesNulls() {
        Transaction jan2026 = new Transaction(100, "expense", 1, makeDate(2026, Calendar.JANUARY, 15, 12, 0, 0), "");
        Transaction feb2026 = new Transaction(200, "income", 2, makeDate(2026, Calendar.FEBRUARY, 1, 0, 0, 0), "");
        Transaction jan2025 = new Transaction(300, "expense", 1, makeDate(2025, Calendar.JANUARY, 20, 10, 0, 0), "");
        Transaction nullDate = new Transaction(50, "expense", 1, null, "");

        List<Transaction> input = Arrays.asList(jan2026, feb2026, jan2025, nullDate, null);

        List<Transaction> monthFiltered = DateRangeHelper.filterByMonth(input, 2026, Calendar.JANUARY);
        assertEquals(1, monthFiltered.size());
        assertSame(jan2026, monthFiltered.get(0));

        List<Transaction> yearFiltered = DateRangeHelper.filterByYear(input, 2026);
        assertEquals(2, yearFiltered.size());
        assertTrue(yearFiltered.contains(jan2026));
        assertTrue(yearFiltered.contains(feb2026));

        assertTrue(DateRangeHelper.filterByMonth(null, 2026, 0).isEmpty());
        assertTrue(DateRangeHelper.filterByYear(null, 2026).isEmpty());
    }
}
