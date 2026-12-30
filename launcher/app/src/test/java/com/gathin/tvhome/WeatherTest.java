package com.gathin.tvhome;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.time.LocalDateTime;
import java.time.ZoneId;

public class WeatherTest {
    private static final ZoneId INDIA = ZoneId.of("Asia/Kolkata");

    private static long at(int day, int hour, int minute) {
        return LocalDateTime.of(2026, 12, day, hour, minute).atZone(INDIA).toInstant().toEpochMilli();
    }

    @Test public void readsTheHoursByTheClock() {
        double[] t = new double[48];
        for (int i = 0; i < 48; i++) t[i] = i < 24 ? i : 40 - i;
        Weather w = new Weather(at(30, 0, 0), t, new int[48], new boolean[48]);
        assertEquals(8, w.at(at(30, 8, 59)));
        assertEquals(9, w.degrees(at(30, 8, 45)));
        assertArrayEquals(new int[] {0, 23}, w.range(at(30, 12, 0), INDIA));
        assertArrayEquals(new int[] {-7, 16}, w.range(at(31, 12, 0), INDIA));
        assertEquals(-1, w.at(at(29, 23, 59)));
        assertEquals(-1, w.at(at(31, 24 - 1, 59) + Weather.HOUR));
    }

    @Test public void marksEveryThreeHours() {
        assertEquals(at(31, 0, 0), Weather.nextMark(at(30, 23, 40), INDIA));
        assertEquals(at(30, 15, 0), Weather.nextMark(at(30, 12, 0), INDIA));
    }

    @Test public void fetchesEachMorningAndEvening() {
        assertTrue(Weather.due(0, at(30, 12, 0), INDIA));
        assertFalse(Weather.due(at(30, 11, 5), at(30, 17, 59), INDIA));
        assertTrue(Weather.due(at(30, 11, 5), at(30, 18, 0), INDIA));
        assertFalse(Weather.due(at(30, 18, 1), at(31, 10, 59), INDIA));
        assertTrue(Weather.due(at(30, 23, 0), at(31, 11, 0), INDIA));
        assertTrue(Weather.due(at(30, 17, 0), at(31, 2, 0), INDIA));
    }

    @Test public void words() {
        assertEquals("Sunny", Weather.words(0, true));
        assertEquals("Clear night", Weather.words(1, false));
        assertEquals("Foggy", Weather.words(45, true));
        assertEquals("Rain", Weather.words(81, true));
        assertEquals("Snow", Weather.words(86, true));
        assertEquals("Thunderstorm", Weather.words(95, true));
    }
}
