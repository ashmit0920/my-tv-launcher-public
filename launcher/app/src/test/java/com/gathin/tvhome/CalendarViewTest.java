package com.gathin.tvhome;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import android.view.KeyEvent;

import org.junit.Test;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Arrays;

public class CalendarViewTest {
    @Test public void monthsOf2027StartOnTheRightDay() {
        int[] lead = {5, 1, 1, 4, 6, 2, 4, 0, 3, 5, 1, 3};
        for (int i = 0; i < 12; i++) assertEquals(lead[i], CalendarView.lead(YearMonth.of(2027, i + 1)));
    }

    @Test public void arrowsPickMonthsInTheYearAndDaysInAMonth() {
        LocalDate first = LocalDate.of(2027, 1, 1);
        assertEquals(LocalDate.of(2026, 12, 1), CalendarView.move(first, KeyEvent.KEYCODE_DPAD_LEFT, false));
        assertEquals(LocalDate.of(2027, 5, 1), CalendarView.move(first, KeyEvent.KEYCODE_DPAD_DOWN, false));
        assertEquals(LocalDate.of(2026, 12, 31), CalendarView.move(first, KeyEvent.KEYCODE_DPAD_LEFT, true));
        assertEquals(LocalDate.of(2027, 1, 8), CalendarView.move(first, KeyEvent.KEYCODE_DPAD_DOWN, true));
    }

    @Test public void nextHoliday() {
        assertEquals(LocalDate.of(2027, 1, 1), Holidays.next(LocalDate.of(2026, 12, 30)));
        assertEquals(LocalDate.of(2028, 1, 1), Holidays.next(LocalDate.of(2027, 12, 26)));
        assertEquals(LocalDate.of(2027, 1, 26), Holidays.next(LocalDate.of(2027, 1, 26)));
        assertEquals(LocalDate.of(2027, 2, 7), Holidays.next(LocalDate.of(2027, 1, 27)));
        assertNull(Holidays.next(LocalDate.of(2030, 12, 26)));
    }

    @Test public void birthdays() {
        java.util.Map<java.time.MonthDay, String> days = Birthdays.parse("# a comment\n24-03 Asha\r\n9/7 Ravi Kumar\n09-07 Bo\n31-02 Nobody\n\n");
        assertEquals(2, days.size());
        assertEquals("Asha's Birthday", days.get(java.time.MonthDay.of(3, 24)));
        assertEquals("Ravi Kumar's Birthday, Bo's Birthday", days.get(java.time.MonthDay.of(7, 9)));
    }

    @Test public void birthdayCardFiveDaysAhead() throws Exception {
        java.io.File dir = java.nio.file.Files.createTempDirectory("birthdays").toFile(), file = new java.io.File(dir, Birthdays.FILE_NAME);
        java.nio.file.Files.write(file.toPath(), "02-01 Asha".getBytes("UTF-8"));
        Birthdays.load(dir);
        LocalDate day = LocalDate.of(2027, 1, 2);
        assertNull(Birthdays.soon(LocalDate.of(2026, 12, 27)));
        assertEquals(day, Birthdays.soon(LocalDate.of(2026, 12, 28)));
        assertEquals(day, Birthdays.soon(day));
        assertNull(Birthdays.soon(LocalDate.of(2027, 1, 3)));
        file.delete();
        dir.delete();
        Birthdays.load(null);
    }

    @Test public void holidays() {
        assertEquals("Diwali", Holidays.on(LocalDate.of(2027, 10, 29)));
        assertEquals("Republic Day", Holidays.on(LocalDate.of(2027, 1, 26)));
        assertNull(Holidays.on(LocalDate.of(2027, 1, 27)));
        assertNull(Holidays.on(LocalDate.of(2028, 10, 29)));
        assertEquals("Diwali", Holidays.on(LocalDate.of(2026, 11, 8)));
        assertEquals("Diwali", Holidays.on(LocalDate.of(2028, 10, 17)));
        assertEquals("Diwali", Holidays.on(LocalDate.of(2029, 11, 5)));
        assertEquals("Diwali", Holidays.on(LocalDate.of(2030, 10, 26)));
        assertEquals("Vasant Panchami, Promise Day", Holidays.on(LocalDate.of(2027, 2, 11)));
        for (int year = 2026; year <= 2030; year++) for (int day = 7; day <= 15; day++) assertTrue(Holidays.on(LocalDate.of(year, 2, day)).contains(" Day"));
    }

    @Test public void blurKeepsAPlainColourAndTurnsThePicture() {
        int[] plain = new int[12];
        Arrays.fill(plain, 0xFF102030);
        assertArrayEquals(plain, CalendarView.blurRows(plain, 4, 3, 2));
        int[] rows = {0xFF000000, 0xFF000000, 0xFFFFFFFF, 0xFFFFFFFF};   // two rows become two columns
        assertArrayEquals(new int[] {0xFF000000, 0xFFFFFFFF, 0xFF000000, 0xFFFFFFFF}, CalendarView.blurRows(rows, 2, 2, 1));
    }
}
