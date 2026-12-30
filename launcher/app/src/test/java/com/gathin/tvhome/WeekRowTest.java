package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;

public class WeekRowTest {
    @Test public void sundayFirst() {
        assertEquals(0, WeekRow.column(DayOfWeek.SUNDAY));
        assertEquals(6, WeekRow.column(DayOfWeek.SATURDAY));
        assertEquals(3, WeekRow.column(LocalDate.of(2026, 12, 30).getDayOfWeek()));
    }
}
