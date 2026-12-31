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
        org.junit.Assert.assertTrue(DayNight.dark("10-garibaldi-lake.jpg"));
    }

    @Test public void drawsAnotherPictureOfTheSameKind() {
        java.util.List<String> names = java.util.Arrays.asList("04-emerald-lake.jpg", "09-midnight-gradient.jpg", "11-norway-aurora.jpg",
                "12-starlit-lake.jpg", "07-mount-baker.jpg");
        java.util.Random random = new java.util.Random(1);
        java.util.Set<String> seen = new java.util.HashSet<>();
        String last = null;
        for (int i = 0; i < 60; i++) {
            String next = DayNight.draw(names, true, last, random);
            assertTrue(DayNight.dark(next));
            assertFalse(next.equals(last));
            seen.add(last = next);
        }
        assertEquals(3, seen.size());
        assertFalse(DayNight.dark(DayNight.draw(names, false, null, random)));
        assertEquals("a.jpg", DayNight.draw(java.util.Arrays.asList("a.jpg"), true, "a.jpg", random));
    }
}
