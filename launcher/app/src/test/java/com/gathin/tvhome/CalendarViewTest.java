package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;

import android.view.KeyEvent;

import org.junit.Test;

import java.time.LocalDate;
import java.time.YearMonth;

public class CalendarViewTest {
    @Test public void opensOn2027UntilThenOnTheCurrentMonth() {
        assertEquals(YearMonth.of(2027, 1), CalendarView.start(LocalDate.of(2026, 12, 30)));
        assertEquals(YearMonth.of(2027, 5), CalendarView.start(LocalDate.of(2027, 5, 9)));
        assertEquals(YearMonth.of(2028, 2), CalendarView.start(LocalDate.of(2028, 2, 1)));
    }

    @Test public void monthsOf2027StartOnTheRightDay() {
        int[] lead = {5, 1, 1, 4, 6, 2, 4, 0, 3, 5, 1, 3};
        for (int i = 0; i < 12; i++) assertEquals(lead[i], CalendarView.lead(YearMonth.of(2027, i + 1)));
        assertEquals(28, YearMonth.of(2027, 2).lengthOfMonth());
    }

    @Test public void arrowsCrossTheYear() {
        assertEquals(YearMonth.of(2026, 12), CalendarView.move(YearMonth.of(2027, 1), KeyEvent.KEYCODE_DPAD_LEFT, false));
        assertEquals(YearMonth.of(2027, 5), CalendarView.move(YearMonth.of(2027, 1), KeyEvent.KEYCODE_DPAD_DOWN, false));
        assertEquals(YearMonth.of(2028, 1), CalendarView.move(YearMonth.of(2027, 1), KeyEvent.KEYCODE_DPAD_DOWN, true));
    }
}
