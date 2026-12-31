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

    @Test public void saysTheOneUsefulThing() {
        double[] t = new double[72];
        for (int i = 0; i < 72; i++) t[i] = i < 24 ? 14 : 10;
        int[] code = new int[72];
        Weather w = new Weather(at(29, 0, 0), t, code, new boolean[72]);
        assertEquals("4° colder than yesterday", w.line(at(30, 8, 0), INDIA));
        assertEquals("About the same as yesterday", w.line(at(31, 8, 0), INDIA));
        code[24 + 18] = 61;
        assertEquals("Rain at 6 PM", w.line(at(30, 8, 20), INDIA));
        for (int i = 24; i < 33; i++) code[i] = 45;
        assertEquals("Fog until 9 AM", w.line(at(30, 7, 20), INDIA));
        for (int i = 24; i < 72; i++) code[i] = 45;
        assertEquals("Fog for many hours", w.line(at(30, 7, 20), INDIA));
    }

    @Test public void knowsALowSun() {
        boolean[] day = new boolean[48];
        for (int i = 7; i < 18; i++) day[i] = true;
        Weather w = new Weather(at(30, 0, 0), new double[48], new int[48], day);
        assertTrue(w.lowSun(at(30, 7, 10)));
        assertTrue(w.lowSun(at(30, 17, 30)));
        assertFalse(w.lowSun(at(30, 12, 0)));
        assertFalse(w.lowSun(at(30, 23, 0)));
        assertEquals(WeatherSky.Kind.LOW_SUN, WeatherSky.kind(0, true, true));
        assertEquals(WeatherSky.Kind.FOG, WeatherSky.kind(45, false, true));
        assertEquals(WeatherSky.Kind.NIGHT, WeatherSky.kind(1, false, false));
    }

    @Test public void readsTheAirAsIndiaDoes() {
        double[] fine = new double[48], coarse = new double[48];
        java.util.Arrays.fill(fine, 120);
        java.util.Arrays.fill(coarse, 100);
        Air air = new Air(at(30, 0, 0), fine, coarse);
        assertEquals(300, air.index(at(30, 23, 0)));
        assertEquals("Poor", Air.words(300));
        assertArrayEquals(new int[] {120, 100}, air.dust(at(30, 5, 0)));
        assertArrayEquals(new int[] {-1, -1}, air.dust(at(29, 5, 0)));
        assertEquals(Air.color(300), Air.dustColor(120, true));
        assertEquals(Air.color(100), Air.dustColor(100, false));
        assertEquals("Very poor", Air.words(301));
        assertEquals("Severe", Air.words(500));
        assertEquals(-1, air.index(at(30, 5, 0)));   // too few hours for a day's mean
        java.util.Arrays.fill(fine, Double.NaN);
        assertEquals(100, air.index(at(30, 23, 0)));
        java.util.Arrays.fill(coarse, 900);
        assertEquals(500, air.index(at(30, 23, 0)));
    }

    @Test public void words() {
        assertEquals("Sunny", Weather.words(0, true));
        assertEquals("Clear night", Weather.words(1, false));
        assertEquals("Foggy", Weather.words(45, true));
        assertEquals("Rain", Weather.words(81, true));
        assertEquals("Snow", Weather.words(86, true));
        assertEquals("Thunderstorm", Weather.words(95, true));
    }

    @org.junit.Test public void warnsOnlyWhenItMatters() {
        java.time.ZoneId utc = java.time.ZoneId.of("UTC");
        int[] code = new int[30];
        boolean[] day = new boolean[30];
        double[] warm = new double[30];
        Weather dry = new Weather(0, warm, code, day);
        org.junit.Assert.assertNull(dry.alert(0, 120, utc));
        org.junit.Assert.assertEquals("Bad air, keep windows shut", dry.alert(0, 300, utc));
        code[4] = code[5] = 61;
        org.junit.Assert.assertEquals("Rain at 4 AM", dry.alert(0, 400, utc));
        org.junit.Assert.assertEquals("Rain until 6 AM", dry.alert(4 * Weather.HOUR, 0, utc));
        code[4] = code[5] = 0;
        code[8] = 45;
        org.junit.Assert.assertEquals("Fog at 8 AM", dry.alert(0, 0, utc));
        code[8] = 61;
        org.junit.Assert.assertNull(dry.alert(0, 0, utc));   // still far off
    }

    @org.junit.Test public void warningComesAndGoes() {
        org.junit.Assert.assertEquals(0, Weather.warning(0), 0);
        org.junit.Assert.assertEquals(0.5f, Weather.warning(250), 0.01f);
        org.junit.Assert.assertEquals(1, Weather.warning(3_000), 0);
        org.junit.Assert.assertEquals(0, Weather.warning(12_000), 0);
        org.junit.Assert.assertEquals(8_000, Weather.steady(12_000));
        org.junit.Assert.assertEquals(3_500, Weather.steady(3_000));
        org.junit.Assert.assertEquals(0, Weather.steady(6_800));
    }
}
