package com.gathin.tvhome;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

import java.time.LocalDate;

public class HolidayArtTest {
    @Test public void eachItsOwn() {
        assertEquals(HolidayArt.Motif.LAMP, HolidayArt.of("Diwali").motif);
        assertEquals(HolidayArt.Motif.COLOURS, HolidayArt.of("Holi").motif);
        assertEquals(HolidayArt.Motif.FLAME, HolidayArt.of("Holika Dahan").motif);
        assertEquals(HolidayArt.Motif.RANGOLI, HolidayArt.of("Bank holiday").motif);
        assertEquals(HolidayArt.Motif.SNOW, HolidayArt.of("Christmas").motif);
        assertEquals(HolidayArt.Motif.BOW, HolidayArt.of("Ram Navami").motif);
        assertEquals(HolidayArt.Motif.FIREWORK, HolidayArt.of("New Year's Day").motif);
    }

    @Test public void theDaysOwnEmoji() {
        assertTrue(HolidayArt.of("Diwali").emoji.startsWith("\uD83E\uDE94"));
        assertTrue(HolidayArt.of("Vasant Panchami, Promise Day").emoji.startsWith("\uD83E\uDE81"));
        assertTrue(HolidayArt.of("Makar Sankranti, Pongal").emoji.startsWith("\uD83E\uDE81"));
        assertTrue(HolidayArt.of("Christmas").emoji.startsWith("\uD83C\uDF84"));
        assertTrue(HolidayArt.of("Rose Day").emoji.startsWith("\uD83C\uDF39"));
        assertTrue(HolidayArt.of("Navratri begins").emoji.startsWith("\uD83D\uDC83"));
        assertTrue(HolidayArt.of("Ram Navami").emoji.startsWith("\uD83C\uDFF9"));
        assertEquals("Yeshu Di Balle Balle!", HolidayArt.of("Christmas").words);
        assertEquals("", HolidayArt.of("New Year's Day").emoji);
    }

    @Test public void noPartyOnDaysOfMourning() {
        assertNull(HolidayArt.of("Muharram*"));
        assertNull(HolidayArt.of("Good Friday"));
    }

    @Test public void everyListedHolidayHasSomething() {
        for (LocalDate day = LocalDate.of(2027, 1, 1); day.getYear() <= 2030; day = day.plusDays(1)) {
            String name = Holidays.on(day);
            if (name != null && !name.contains("Good Friday") && !name.startsWith("Muharram")) assertNotNull(name, HolidayArt.of(name));
        }
    }
}
