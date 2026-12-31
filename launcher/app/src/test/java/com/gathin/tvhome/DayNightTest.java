package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

public class DayNightTest {
    @Test public void changesAtBothTimes() {
        assertFalse(DayNight.isDay(389, 390, 1110));
        assertTrue(DayNight.isDay(390, 390, 1110));
        assertTrue(DayNight.isDay(1109, 390, 1110));
        assertFalse(DayNight.isDay(1110, 390, 1110));
    }

    @Test public void nightThatStartsAfterMidnight() {
        assertTrue(DayNight.isDay(30, 420, 60));
        assertFalse(DayNight.isDay(60, 420, 60));
        assertTrue(DayNight.isDay(1400, 420, 60));
    }

    @Test public void times() {
        assertEquals("6:30 AM", DayNight.time(390));
        assertEquals("6:30 PM", DayNight.time(1110));
        assertEquals("12:00 AM", DayNight.time(0));
        assertEquals("12:15 PM", DayNight.time(735));
    }

    @Test public void turnedByHandLastsUntilTheNextChange() {
        org.junit.Assert.assertEquals(60, DayNight.left(1050, 1110));
        org.junit.Assert.assertEquals(420, DayNight.left(1410, 390));
        org.junit.Assert.assertEquals(1440, DayNight.left(390, 390));
        org.junit.Assert.assertTrue(DayNight.dark("09-midnight-gradient.jpg"));
        org.junit.Assert.assertFalse(DayNight.dark("04-emerald-lake.jpg"));
    }
}
