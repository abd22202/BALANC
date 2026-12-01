package com.example.balanc.database;

import org.junit.Test;

import java.util.Date;

import static org.junit.Assert.*;

public class DateConverterTest {

    @Test
    public void fromDate_roundTripsTimestampAndHandlesNull() {
        long timestamp = 1700000000000L;
        Date date = DateConverter.fromDate(timestamp);
        assertNotNull(date);
        assertEquals(timestamp, date.getTime());
        assertEquals(Long.valueOf(timestamp), DateConverter.fromDate(date));

        assertNull(DateConverter.fromDate((Long) null));
        assertNull(DateConverter.fromDate((Date) null));
    }

    @Test
    public void entityModels_constructAndUpdateFieldsCorrectly() {
        Date now = new Date(1700000000000L);

        Transaction tx = new Transaction(45.5, "expense", 3, now, "Lunch");
        tx.setId(10);
        tx.setAmount(50.0);
        tx.setType("income");
        tx.setCategoryId(4);
        tx.setDate(now);
        tx.setNote("Updated");
        assertEquals(10, tx.getId());
        assertEquals(50.0, tx.getAmount(), 0.0001);
        assertEquals("income", tx.getType());
        assertEquals(4, tx.getCategoryId());
        assertEquals(now, tx.getDate());
        assertEquals("Updated", tx.getNote());
        assertEquals(0, new Transaction().getId());

        Category cat = new Category("Food", "🍔", 0xFF0000);
        cat.setId(2);
        cat.setName("Drinks");
        cat.setIcon("☕");
        cat.setColor(0x00FF00);
        assertEquals(2, cat.getId());
        assertEquals("Drinks", cat.getName());
        assertEquals("☕", cat.getIcon());
        assertEquals(0x00FF00, cat.getColor());
        assertNull(new Category().getName());

        Budget budget = new Budget(5, 2026, 2, 500.0);
        budget.setId(7);
        budget.setMonth(6);
        budget.setYear(2027);
        budget.setCategoryId(3);
        budget.setLimitAmount(750.0);
        assertEquals(7, budget.getId());
        assertEquals(6, budget.getMonth());
        assertEquals(2027, budget.getYear());
        assertEquals(3, budget.getCategoryId());
        assertEquals(750.0, budget.getLimitAmount(), 0.0001);
        assertEquals(0, new Budget().getId());

        Setting setting = new Setting("currency", "USD");
        setting.setKey("theme");
        setting.setValue("dark");
        assertEquals("theme", setting.getKey());
        assertEquals("dark", setting.getValue());
        assertNull(new Setting().getKey());
    }
}
